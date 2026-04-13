JAVA_HOME_21 = /opt/homebrew/Cellar/openjdk@21/21.0.8/libexec/openjdk.jdk/Contents/Home
ENV_FILE = .env

.PHONY: build run test clean

# Load .env file if it exists
ifneq (,$(wildcard $(ENV_FILE)))
include $(ENV_FILE)
export
endif

build:
	JAVA_HOME=$(JAVA_HOME_21) mvn clean compile

package:
	JAVA_HOME=$(JAVA_HOME_21) mvn clean package -DskipTests

run:
	JAVA_HOME=$(JAVA_HOME_21) mvn spring-boot:run -Dspring-boot.run.profiles=dev

test:
	JAVA_HOME=$(JAVA_HOME_21) mvn test

clean:
	mvn clean

