Write-Host "=== Iniciando Cliente de Jogo da Velha ===" -ForegroundColor Green
cd "e:\Trabalhos e Git\ClienteServidor\Cliente"
Write-Host "Compilando arquivos..." -ForegroundColor Yellow
javac *.java
Write-Host "Conectando ao servidor em localhost:3000..." -ForegroundColor Yellow
java Cliente localhost 3000
