#!/bin/bash
# sync.sh - Mantener en sync con GitHub

set -e

BRANCH=$(git rev-parse --abbrev-ref HEAD)
REMOTE="origin"

echo "🔄 Sincronizando $BRANCH con $REMOTE..."

# Pull cambios remotos
echo "📥 Pull..."
git pull $REMOTE $BRANCH

# Verificar cambios locales
if [[ -n $(git status -s) ]]; then
    echo ""
    echo "📝 Cambios locales detectados:"
    git status -s
    echo ""
    
    read -p "¿Commitear y pushear? (y/n): " -n 1 -r
    echo
    
    if [[ $REPLY =~ ^[Yy]$ ]]; then
        read -p "Mensaje de commit: " MESSAGE
        
        git add .
        git commit -m "$MESSAGE"
        
        echo "📤 Push..."
        git push $REMOTE $BRANCH
        
        echo "✅ Sincronizado"
    fi
else
    echo "✅ Nada que sincronizar"
fi

git log --oneline -3
