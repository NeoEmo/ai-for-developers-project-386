.PHONY: setup start-jar run test test-browser build-css contract-check check docker-check

setup start-jar run test test-browser build-css contract-check check docker-check:
	$(MAKE) -C app $@
