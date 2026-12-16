.PHONY: setup setup-win start-jar start-jar-win run run-win test test-win build-css

setup setup-win start-jar start-jar-win run run-win test test-win build-css:
	$(MAKE) -C app $@
