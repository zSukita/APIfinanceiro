#!/bin/bash

echo "=== API Financeiro - Setup Script ==="
echo ""

# Verificar se Docker está instalado
if ! command -v docker &> /dev/null; then
    echo "❌ Docker não está instalado. Por favor, instale o Docker primeiro."
    exit 1
fi

# Verificar se docker-compose está instalado
if ! command -v docker-compose &> /dev/null; then
    echo "❌ docker-compose não está instalado. Por favor, instale o docker-compose primeiro."
    exit 1
fi

echo "✅ Docker instalado: $(docker --version)"
echo "✅ Docker Compose instalado: $(docker-compose --version)"
echo ""

# Perguntar se o usuário quer rodar com Docker
read -p "Deseja rodar a aplicação com Docker Compose? (s/n): " -n 1 -r
echo ""

if [[ $REPLY =~ ^[Ss]$ ]]; then
    echo "🚀 Iniciando containers..."
    docker-compose up -d
    
    echo ""
    echo "⏳ Aguardando banco de dados ficar disponível..."
    until docker exec postgres-finance pg_isready -U postgres -d finance_db &> /dev/null; do
        echo "   Aguardando..."
        sleep 5
    done
    
    echo "✅ Banco de dados pronto!"
    echo ""
    echo "📊 Aplicação disponível em:"
    echo "   - API: http://localhost:8080"
    echo "   - Swagger UI: http://localhost:8080/swagger-ui.html"
    echo "   - pgAdmin: http://localhost:5050"
    echo "     (Email: admin@admin.com | Senha: admin)"
    echo ""
    echo "🛑 Para parar os containers: docker-compose down"
    echo "🗑️  Para remover tudo: docker-compose down -v"
else
    echo "💡 Para rodar manualmente:"
    echo "   1. docker-compose up -d db"
    echo "   2. mvn spring-boot:run -Dspring-boot.run.profiles=dev"
fi