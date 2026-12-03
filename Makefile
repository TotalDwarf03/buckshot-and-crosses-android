.DEFAULT_GOAL := help

# The spacing and comments in this Makefile are intentionally formatted to
# allow the `make` command to display a nicely formatted list of available
# targets and their descriptions.

# Single hash symbols (#) are used for comments that are not displayed in
# the `make` output, while double hash symbols (##) are used for comments
# that are displayed when running `make` without any arguments or with the
# `make help` command.

# To add breaks between sections in the `make` output, simply add a comment line with
# double hash symbols and some spacing, as shown below.

##
## -----------------------------------------------
## Makefile for Buckshot and Crosses Android
## -----------------------------------------------
##

.PHONY: help
help:       ## This help message.
	@sed -ne '/@sed/!s/## //p' $(MAKEFILE_LIST)

##

.PHONY: test
test:       ## Run unit tests.
	./gradlew :app:testDebugUnitTest

.PHONY: build
build:      ## Creates a debug APK to test build.
	./gradlew :app:assembleDebug

.PHONY: lint
lint:       ## Lint the project.
	./gradlew :app:lintDebug

.PHONY: fmt
fmt:        ## Format the project.
	./gradlew spotlessApply

.PHONY: fmt-docs
fmt-docs:   ## Run Markdownlint.
	npx markdownlint . --fix

##