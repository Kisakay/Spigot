#/bin/bash
find src/ | entr -r sh -c './patch.sh && mvn package && cp target/PalaDrillSpigot.jar ./server/plugins/ && cd ./server/; java -jar server.jar'