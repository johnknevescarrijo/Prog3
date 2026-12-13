#!/bin/bash
cd src
javac com/appteste/model/*.java com/appteste/service/*.java com/appteste/server/*.java
cd ..
java -cp src com.appteste.server.HttpServerApp