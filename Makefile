.PHONY: setup start-jar run test build-css check

setup start-jar run test build-css check:
	$(MAKE) -C app $@
