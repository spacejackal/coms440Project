comp:
	javac -g *.java
	jar cvfe Myc.jar Myc *.class

clean:
	rm *.class
	rm *.jar
	rm *.lexer
	rm *.parser
	rm *.type
	rm *.j

cleanWin:
	del *.class
	del *.jar
	del *.lexer
	del *.parser
	del *.type
	del *.j
	
runNoArg: 
	java -jar Myc.jar

run0Arg:
	java -jar Myc.jar -0

runTests:
	Echo "This is running the test with no arguments"
	make runNoArg
	

	Echo "this is running the test with -0 arguments"
	make run0Arg