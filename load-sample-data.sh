#!/bin/bash

# Load Sample Data Script for Scholarix Vector Search

BASE_URL="http://localhost:8089"

echo "Loading sample data into Scholarix Vector Search..."
echo "=============================================="

# Load profiles
echo ""
echo "Loading user profiles..."
curl -X POST "$BASE_URL/api/profiles/ingest/batch" \
  -H "Content-Type: application/json" \
  -d @sample-data/profiles.json \
  -w "\nHTTP Status: %{http_code}\n"

echo ""
echo "Waiting 2 seconds..."
sleep 2

# Load scholarships
echo ""
echo "Loading scholarships..."
curl -X POST "$BASE_URL/api/scholarships/ingest/batch" \
  -H "Content-Type: application/json" \
  -d @sample-data/scholarships.json \
  -w "\nHTTP Status: %{http_code}\n"

echo ""
echo "=============================================="
echo "Sample data loaded successfully!"
echo ""
echo "Try these commands:"
echo ""
echo "1. Search scholarships for Alice (CS student):"
echo "   curl -X POST '$BASE_URL/api/search/scholarships-for-user?topK=3' \\"
echo "     -H 'Content-Type: application/json' \\"
echo "     -d '{\"userId\":1,\"fullName\":\"Alice Johnson\",\"major\":\"Computer Science\",\"gpa\":3.9,\"degreeLevel\":\"UNDERGRAD\"}'"
echo ""
echo "2. Enhanced search:"
echo "   curl -X POST '$BASE_URL/api/search/enhanced?topK=3' \\"
echo "     -H 'Content-Type: application/json' \\"
echo "     -d '{\"userId\":3,\"fullName\":\"Maria Garcia\",\"major\":\"Mechanical Engineering\",\"gpa\":3.8,\"degreeLevel\":\"UNDERGRAD\"}'"
echo ""
echo "3. Query search:"
echo "   curl -X POST '$BASE_URL/api/search/query?topK=3' \\"
echo "     -H 'Content-Type: application/json' \\"
echo "     -d '{\"query\":\"scholarships for women in engineering\"}'"
echo ""
echo "Or visit: http://localhost:8089/swagger-ui.html"
