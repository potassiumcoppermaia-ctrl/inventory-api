#!/bin/bash
# Intentionally delay first-time PostgreSQL initialisation so the app
# can start before the database is ready (startup race demo).
echo "Delaying PostgreSQL initialisation by 15 seconds..."
sleep 15
echo "PostgreSQL initialisation delay complete."
