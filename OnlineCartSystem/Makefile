# Makefile for Online Cart System

# Directories
SRC_DIR := .
BIN_DIR := bin
LIB_DIR := lib

# Java Compiler and Runner
JC := javac
JFLAGS := -d $(BIN_DIR) -cp "$(SRC_DIR):$(LIB_DIR)/*"
JVM := java
JVMFLAGS := -cp "$(BIN_DIR):$(LIB_DIR)/*"
MAIN_CLASS := Main

# Find all .java files in the current directory and subdirectories
SOURCES := $(shell find $(SRC_DIR) -name '*.java')

# Default target
all: build

# Target to create the bin directory and compile all Java files
build:
	@echo "Compiling Java files..."
	@mkdir -p $(BIN_DIR)
	$(JC) $(JFLAGS) $(SOURCES)
	@echo "Compilation successful!"

# Target to run the application
run: build
	@echo "Running the application..."
	@$(JVM) $(JVMFLAGS) $(MAIN_CLASS)

# Target to clean up compiled files
clean:
	@echo "Cleaning up..."
	rm -rf $(BIN_DIR)
	@echo "Clean completed."

.PHONY: all build run clean
