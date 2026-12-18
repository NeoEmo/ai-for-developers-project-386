.PHONY: setup start-jar run test build-css contract-check check

setup start-jar run test build-css contract-check check:
	$(MAKE) -C app $@
