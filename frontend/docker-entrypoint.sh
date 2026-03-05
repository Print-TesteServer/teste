#!/usr/bin/env sh

echo "================================================================="
echo " Aplicação disponível em: http://localhost:8081"
echo " API backend:              http://localhost:8080/api"
echo "================================================================="

exec nginx -g 'daemon off;'

