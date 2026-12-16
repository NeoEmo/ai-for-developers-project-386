.PHONY: setup start-jar run test build-css

setup start-jar run test build-css:
	$(MAKE) -C app $@
