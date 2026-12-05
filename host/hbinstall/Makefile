ifdef PS5_PAYLOAD_SDK
    include $(PS5_PAYLOAD_SDK)/toolchain/prospero.mk
else
    $(error PS5_PAYLOAD_SDK is undefined)
endif

ELF := elf-launcher-install.elf
CFLAGS := -Wall -Werror -O2 -I/tmp/elfldr-src
ifdef EL_HTTP_PORT
CFLAGS += -DEL_HTTP_PORT=$(EL_HTTP_PORT)
endif
LDADD := -lSceIpmi -lkernel_web -lSceLibcInternal -lSceNet -lSceSsl -lSceHttp -lSceSystemService -lSceUserService -lpthread

all: $(ELF)

ELFLDR_SRC := /tmp/elfldr-src
ASSETS := sce_sys/param.json sce_sys/icon0.png sce_sys/pic1.png webapp/index.html \
	icons/launcher-home.jpg icons/x-f1reball-x.jpg icons/wk-store.png assets/bootstrap.elf
ELFLDR_DEPS := $(ELFLDR_SRC)/elfldr.c $(ELFLDR_SRC)/elfldr.h $(ELFLDR_SRC)/pt.c $(ELFLDR_SRC)/pt.h

$(ELF): main.c iconsmall.c iconsmall.h elfldr_boot.c notify.c notify.h update_impl.inc $(ASSETS) $(ELFLDR_DEPS)
	$(CC) $(CFLAGS) -o $@ main.c iconsmall.c elfldr_boot.c notify.c /tmp/elfldr-src/elfldr.c /tmp/elfldr-src/pt.c $(LDADD)

clean:
	rm -f $(ELF)
