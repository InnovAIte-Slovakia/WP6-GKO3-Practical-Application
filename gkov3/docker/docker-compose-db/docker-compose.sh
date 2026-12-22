#!/bin/bash
c="$( cd "$( dirname "${BASH_SOURCE[0]}" )" && pwd )"

pushd $c/
docker compose down
docker compose pull
docker compose up -d
docker ps
popd
