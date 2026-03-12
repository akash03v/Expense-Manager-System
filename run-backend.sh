#!/bin/bash
echo "Starting ExpenseFlow Backend..."
cd "$(dirname "$0")/backend"
mvn spring-boot:run
