# Comandos remoto/SSH

.PHONY: remote-status remote-push remote-pull remote-log remote-sync remote-fetch remote-branches remote-delete remote-diff

# Ver remoto
remote-status:
	git remote -v

# Push actual rama
remote-push:
	git push -u origin $$(git rev-parse --abbrev-ref HEAD)

# Pull actual rama
remote-pull:
	git pull origin $$(git rev-parse --abbrev-ref HEAD)

# Ver log remoto
remote-log:
	git log --oneline --graph origin/develop origin/main -10

# Sincronizar completo
remote-sync:
	@bash sync.sh

# Fetch everything
remote-fetch:
	git fetch --all --prune

# Listar ramas remotas
remote-branches:
	git branch -r

# Borrar rama remota (uso: make remote-delete BRANCH=feature/favoritos)
remote-delete:
	git push origin --delete $(BRANCH)

# Ver cambios vs remoto
remote-diff:
	git diff origin/$$(git rev-parse --abbrev-ref HEAD)
