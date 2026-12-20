#!/bin/bash

mkdir -p .github/badges

# Build combined content of all Java files
ALL_CONTENT=""
for file in $(cat java_files.txt); do
  FILE_CONTENT=$(cat "$file")
  ALL_CONTENT="${ALL_CONTENT}--- File: $file ---\n${FILE_CONTENT}\n\n"
done

# Load prompts from the markdown source-of-truth file
PROMPTS_FILE=".github/scripts/ai_prompts.md"
SYSTEM_PROMPT=$(awk '/^## System Prompt$/{p=1;next} p && /^---$/{exit} p' "$PROMPTS_FILE")
USER_PROMPT=$(awk '/^## User Prompt$/{p=1;next} p && /^>/{next} p' "$PROMPTS_FILE")

# Pre-build request bodies using jq (handles all JSON escaping automatically)
OPENAI_BODY=$(jq -n \
  --arg sys "$SYSTEM_PROMPT" \
  --arg usr "${USER_PROMPT}

Code:
${ALL_CONTENT}" \
  '{"model": "gpt-5-mini", "messages": [{"role": "system", "content": $sys}, {"role": "user", "content": $usr}], "max_completion_tokens": 4000, "store": true}')

GEMINI_BODY=$(jq -n \
  --arg sys "$SYSTEM_PROMPT" \
  --arg usr "${USER_PROMPT}

Code:
${ALL_CONTENT}" \
  '{"system_instruction": {"parts": [{"text": $sys}]}, "contents": [{"role": "user", "parts": [{"text": $usr}]}], "generationConfig": {"maxOutputTokens": 4000}}')

# Send all files in a single request with retry logic
MAX_RETRIES=3
RETRY_COUNT=0
RESPONSE=""

# Check if API key is set
if [ -z "${OPENAI_API_KEY}" ]; then
  echo "❌ ERROR: OPENAI_API_KEY secret is not configured"
  echo "Please add your OpenAI API key to GitHub repository secrets"
  RESPONSE="⚠️ **AI Review Unavailable** (-20 points): OpenAI API key not configured. Please add OPENAI_API_KEY to repository secrets, or ask your teacher, Barak, to add a key for you."
  echo "## AI Code Review" > .github/badges/review.md
  echo "" >> .github/badges/review.md
  echo "$RESPONSE" >> .github/badges/review.md
  
  # Apply penalty for missing AI review
  ORIGINAL_GRADE="${BASE_GRADE}"
  ADJUSTED_GRADE=$((ORIGINAL_GRADE - 20))
  if [ $ADJUSTED_GRADE -lt 0 ]; then
    ADJUSTED_GRADE=0
  fi
  
  # Update grade badge
  if [ $ADJUSTED_GRADE -ge 90 ]; then
    COLOR="brightgreen"
  elif [ $ADJUSTED_GRADE -ge 70 ]; then
    COLOR="green"
  elif [ $ADJUSTED_GRADE -ge 50 ]; then
    COLOR="yellow"
  else
    COLOR="red"
  fi
  
  REPO_NAME="${REPO_NAME}"
  OWNER="${REPO_OWNER}"
  RUN_ID="${RUN_ID}"
  TEST_REPORT_URL="https://github.com/${OWNER}/${REPO_NAME}/actions/runs/${RUN_ID}"
  echo "[![Grade](https://img.shields.io/badge/Grade-${ADJUSTED_GRADE}%25-${COLOR})](${TEST_REPORT_URL}) *(Original: ${ORIGINAL_GRADE}%, Penalties: -20)*" > .github/badges/grade.md
  
  echo "adjusted_grade=$ADJUSTED_GRADE" >> $GITHUB_OUTPUT
  exit 0
fi

while [ $RETRY_COUNT -lt $MAX_RETRIES ]; do
  RAW_RESPONSE=$(curl -s https://api.openai.com/v1/chat/completions \
    -H "Content-Type: application/json" \
    -H "Authorization: Bearer ${OPENAI_API_KEY}" \
    -d "$OPENAI_BODY")

  # Check for API errors first
  ERROR_MSG=$(echo "$RAW_RESPONSE" | jq -r '.error.message // empty')
  if [ -n "$ERROR_MSG" ]; then
    echo "API Error: $ERROR_MSG"
    echo "Full response: $RAW_RESPONSE"
  fi

  # Extract the content
  RESPONSE=$(echo "$RAW_RESPONSE" | jq -r '.choices[0].message.content // empty')

  # Check if response is not null or empty
  if [ -n "$RESPONSE" ]; then
    echo "API request successful"
    break
  fi

  RETRY_COUNT=$((RETRY_COUNT + 1))
  if [ $RETRY_COUNT -lt $MAX_RETRIES ]; then
    echo "API response was null/empty. Retrying in 5 seconds... (Attempt $((RETRY_COUNT + 1))/$MAX_RETRIES)"
    sleep 5
  else
    echo "API request failed after $MAX_RETRIES attempts"
    RESPONSE="⚠️ **AI Review Unavailable** (-20 points): API request failed. Please check back later."
  fi
done

echo "## AI Code Review" > .github/badges/review.md
echo "" >> .github/badges/review.md
echo "$RESPONSE" >> .github/badges/review.md

# Check for violations and update grade
CODING_STANDARD_PENALTY=0
DUPLICATE_CODE_PENALTY=0
MAGIC_NUMBERS_PENALTY=0
REQUIRED_PATTERN_PENALTY=0
AI_REVIEW_UNAVAILABLE_PENALTY=0

if grep -q "⚠️ \*\*AI Review Unavailable\*\*" .github/badges/review.md; then
  AI_REVIEW_UNAVAILABLE_PENALTY=20
fi

if grep -q "❌ Duplicate Code" .github/badges/review.md; then
  DUPLICATE_CODE_PENALTY=10
fi

if grep -q "❌ Magic Numbers" .github/badges/review.md; then
  MAGIC_NUMBERS_PENALTY=5
fi

if grep -q "❌ Required Pattern" .github/badges/review.md; then
  REQUIRED_PATTERN_PENALTY=10
fi

TOTAL_PENALTY=$((CODING_STANDARD_PENALTY + DUPLICATE_CODE_PENALTY + MAGIC_NUMBERS_PENALTY + REQUIRED_PATTERN_PENALTY + AI_REVIEW_UNAVAILABLE_PENALTY))

# Save OpenAI penalties for combined output at the end
OPENAI_DUPLICATE_PENALTY=$DUPLICATE_CODE_PENALTY
OPENAI_MAGIC_PENALTY=$MAGIC_NUMBERS_PENALTY
OPENAI_REQUIRED_PATTERN_PENALTY=$REQUIRED_PATTERN_PENALTY
OPENAI_AI_UNAVAILABLE_PENALTY=$AI_REVIEW_UNAVAILABLE_PENALTY

# Try each model in order; 3 retries per model with exponential backoff on rate-limit errors
MODELS="gemini-3.1-flash-lite gemini-3.0-flash gemini-2.5-flash gemini-2.5-flash-lite"
RESPONSE=""
SUCCESS=false

# Check if API key is set
if [ -z "${GEMINI_API_KEY}" ]; then
  echo "❌ ERROR: GEMINI_API_KEY secret is not configured"
  echo "Please add your Gemini API key to GitHub repository secrets"
  RESPONSE="⚠️ **Gemini Review Unavailable**: Gemini API key not configured. Please add GEMINI_API_KEY to repository secrets."
  echo "## Gemini AI Code Review" > .github/badges/gemini_review.md
  echo "" >> .github/badges/gemini_review.md
  echo "$RESPONSE" >> .github/badges/gemini_review.md
  echo "duplicate_code_penalty=0" >> $GITHUB_OUTPUT
  echo "magic_numbers_penalty=0" >> $GITHUB_OUTPUT
  echo "required_pattern_penalty=0" >> $GITHUB_OUTPUT
  exit 0
fi

for MODEL in $MODELS; do
  echo "Trying Gemini model: $MODEL"
  ATTEMPT=0
  while [ $ATTEMPT -lt 3 ]; do
    RAW_RESPONSE=$(curl -s "https://generativelanguage.googleapis.com/v1beta/models/${MODEL}:generateContent" \
    -H "x-goog-api-key: ${GEMINI_API_KEY}" \
    -H "Content-Type: application/json" \
    -X POST \
    -d "$GEMINI_BODY")

  # Parse response and error
  ERROR_CODE=$(echo "$RAW_RESPONSE" | jq -r '.error.code // empty')
  ERROR_MSG=$(echo "$RAW_RESPONSE" | jq -r '.error.message // empty')
  RESPONSE=$(echo "$RAW_RESPONSE" | jq -r '.candidates[0].content.parts[0].text // empty')

  if [ -n "$RESPONSE" ]; then
    echo "Gemini API request successful with model $MODEL"
    SUCCESS=true
    break 2
  fi

  if [ -n "$ERROR_MSG" ]; then
    echo "Gemini API Error ($MODEL): $ERROR_MSG"
    if echo "$ERROR_CODE $ERROR_MSG" | grep -qi "429\|quota\|rate.limit\|too many\|high demand\|resource.exhausted"; then
      WAIT_TIME=$(awk "BEGIN{printf \"%.1f\", (2^$ATTEMPT) + ($RANDOM % 1000) / 1000.0}")
      echo "Rate limit on $MODEL. Waiting ${WAIT_TIME}s (attempt $((ATTEMPT + 1))/3)..."
      sleep "$WAIT_TIME"
      ATTEMPT=$((ATTEMPT + 1))
    else
      echo "Non-traffic error with $MODEL. Trying next model."
      break
    fi
  else
    WAIT_TIME=$(awk "BEGIN{printf \"%.1f\", (2^$ATTEMPT) + ($RANDOM % 1000) / 1000.0}")
    echo "Empty response from $MODEL. Waiting ${WAIT_TIME}s (attempt $((ATTEMPT + 1))/3)..."
    sleep "$WAIT_TIME"
    ATTEMPT=$((ATTEMPT + 1))
  fi
done
if [ "$SUCCESS" = "true" ]; then break; fi
echo "Model $MODEL exhausted retries. Trying next model."
done

if [ "$SUCCESS" = "false" ]; then
  RESPONSE="⚠️ **Gemini Review Unavailable**: All models are currently unavailable. Please check back later."
fi

echo "## Gemini AI Code Review" > .github/badges/gemini_review.md
echo "" >> .github/badges/gemini_review.md
echo "$RESPONSE" >> .github/badges/gemini_review.md

# Output individual penalties — final grade calculated in Calculate Final Grade step
DUPLICATE_CODE_PENALTY=0
MAGIC_NUMBERS_PENALTY=0
REQUIRED_PATTERN_PENALTY=0

if grep -q "❌ Duplicate Code" .github/badges/gemini_review.md; then
  DUPLICATE_CODE_PENALTY=10
fi

if grep -q "❌ Magic Numbers" .github/badges/gemini_review.md; then
  MAGIC_NUMBERS_PENALTY=5
fi

if grep -q "❌ Required Pattern" .github/badges/gemini_review.md; then
  REQUIRED_PATTERN_PENALTY=10
fi

# Output combined max penalties from both OpenAI and Gemini reviews
FINAL_DUPLICATE=$(( OPENAI_DUPLICATE_PENALTY > DUPLICATE_CODE_PENALTY ? OPENAI_DUPLICATE_PENALTY : DUPLICATE_CODE_PENALTY ))
FINAL_MAGIC=$(( OPENAI_MAGIC_PENALTY > MAGIC_NUMBERS_PENALTY ? OPENAI_MAGIC_PENALTY : MAGIC_NUMBERS_PENALTY ))
FINAL_PATTERN=$(( OPENAI_REQUIRED_PATTERN_PENALTY > REQUIRED_PATTERN_PENALTY ? OPENAI_REQUIRED_PATTERN_PENALTY : REQUIRED_PATTERN_PENALTY ))

echo "duplicate_code_penalty=$FINAL_DUPLICATE" >> $GITHUB_OUTPUT
echo "magic_numbers_penalty=$FINAL_MAGIC" >> $GITHUB_OUTPUT
echo "required_pattern_penalty=$FINAL_PATTERN" >> $GITHUB_OUTPUT
echo "ai_unavailable_penalty=$OPENAI_AI_UNAVAILABLE_PENALTY" >> $GITHUB_OUTPUT
