#!/usr/bin/env bash
latest=$(ls -d reports/*_allure 2>/dev/null | sort | tail -n 1)

if [ -z "$latest" ]; then
  echo "No Allure reports found in 'reports/'. Check the 'report.type=' property in the 'src/test/resources/config.properties' file."
  exit 1
fi

echo "Opening $latest..."
.node/node_modules/.bin/allure open "$latest"