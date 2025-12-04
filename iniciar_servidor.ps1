Write-Host "=== Iniciando Servidor de Jogo da Velha ===" -ForegroundColor Green
cd "e:\Trabalhos e Git\ClienteServidor\Servidor"
Write-Host "Compilando arquivos..." -ForegroundColor Yellow
javac *.java
Write-Host "Iniciando servidor na porta 3000..." -ForegroundColor Yellow
java Servidor 3000
