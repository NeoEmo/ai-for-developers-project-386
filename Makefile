.PHONY: setup start-jar run test test-browser build-css contract-check check

setup start-jar run test test-browser build-css contract-check check:
	$(MAKE) -C app $@
