#/bin/bash
find src/ | entr -r sh -c 'mvn package && cp target/PalaDrillSpigot.jar ./server/plugins/ && cd ./server/; java -jar server.jar'