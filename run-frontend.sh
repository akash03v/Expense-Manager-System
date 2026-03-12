#!/bin/bash
echo "Starting ExpenseFlow Frontend..."
cd "$(dirname "$0")/frontend"
mvn javafx:run
