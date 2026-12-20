#!/bin/bash
#load common script and check programs

. common_script.sh
check_program javac
check_program java
get_source_files java

#compile all .java files

export CLASSPATH=$CLASSPATH:/usr/share/java/junit4.jar
javac -Xlint:deprecation *.java
#load common script and check programs