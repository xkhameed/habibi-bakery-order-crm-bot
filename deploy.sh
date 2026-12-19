#!/bin/bash
# Habibi Bakery: yangi versiyani serverga chiqarish (habibibakery.uz)
#   ./deploy.sh   — testlar + build, serverga yuklash, botni qayta ishga tushirish
set -e
cd "$(dirname "$0")"
SERVER=ubuntu@176.96.255.107
./mvnw -q clean package
scp -q target/habibi-bakery-0.0.1-SNAPSHOT.jar $SERVER:/tmp/app.jar
ssh $SERVER 'sudo cp /opt/habibi-bakery/app.jar /opt/habibi-bakery/app.jar.prev && sudo install -o habibi -g habibi -m 644 /tmp/app.jar /opt/habibi-bakery/app.jar && rm /tmp/app.jar && sudo systemctl restart habibi-bakery'
echo "⏳ Bot qayta ishga tushmoqda..."; sleep 30
ssh $SERVER 'systemctl is-active habibi-bakery && sudo journalctl -u habibi-bakery -n 200 --no-pager | grep -E "Started HabibiBakery|ERROR" | tail -3'
echo "✅ Tayyor: https://habibibakery.uz"
