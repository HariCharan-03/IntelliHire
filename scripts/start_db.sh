#!/bin/bash
# Start isolated IntelliHire MySQL instance on port 3307
echo "Starting IntelliHire MySQL on port 3307..."
/opt/homebrew/opt/mysql/bin/mysqld --port=3307 --socket=/tmp/mysql_brew.sock --mysqlx=OFF --datadir=/opt/homebrew/var/mysql > /dev/null 2>&1 &
echo "IntelliHire MySQL started on port 3307."
