@echo off
set "JAVA_HOME=C:\Program Files\Java\jdk-17"
set "M2_HOME=C:\Program Files (x86)\apache-maven-3.9.11-bin\apache-maven-3.9.11"
cd /d d:\Desktop\fastapi_test\java
start "" cmd /c ""%JAVA_HOME%\bin\java.exe" -classpath "%M2_HOME%\boot\plexus-classworlds-2.9.0.jar" "-Dmaven.home=%M2_HOME%" "-Dclassworlds.conf=%M2_HOME%\bin\m2.conf" "-Dmaven.multiModuleProjectDirectory=d:\Desktop\fastapi_test\java" org.codehaus.classworlds.Launcher spring-boot:run > .mvn.log 2>&1"
