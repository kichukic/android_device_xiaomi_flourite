# SPDX-FileCopyrightText: 2026 The LineageOS Project
# SPDX-License-Identifier: Apache-2.0

LOCAL_PATH := $(call my-dir)

ifeq ($(TARGET_DEVICE),flourite)

# The generated vendor/xiaomi/flourite/Android.mk, which is read after this file,
# adds the firmware images with this LineageOS helper. Without it the calls
# expand to nothing and the images are left out.
# $(call add-radio-file-sha1-checked,path,sha1)
ifndef add-radio-file-sha1-checked
define add-radio-file-sha1-checked
  $(eval flourite_radio := $(LOCAL_PATH)/$(1))
  $(eval flourite_sha1 := $(shell sha1sum "$(flourite_radio)" | cut -d" " -f 1))
  $(if $(filter $(flourite_sha1),$(2)),
    $(call add-radio-file,$(1)),
    $(error $(flourite_radio) SHA1 mismatch ($(flourite_sha1) != $(2))))
endef
endif

include kernel/xiaomi/flourite-build/lineage.mk

# Stock ships these PCI helpers as self-contained ARM32 executables on an
# otherwise 64-bit-only product. Treat them as target prebuilts so Android 17
# does not reject them as ELF files installed through PRODUCT_COPY_FILES.
include $(CLEAR_VARS)
LOCAL_MODULE := ispv4_utils_lspci
LOCAL_MODULE_OWNER := xiaomi
LOCAL_MODULE_CLASS := EXECUTABLES
LOCAL_MODULE_TAGS := optional
LOCAL_SRC_FILES := ../../../vendor/xiaomi/flourite/proprietary/odm/bin/ispv4_utils_lspci
LOCAL_MODULE_PATH := $(TARGET_OUT_ODM)/bin
LOCAL_CHECK_ELF_FILES := false
LOCAL_STRIP_MODULE := false
include $(BUILD_PREBUILT)

include $(CLEAR_VARS)
LOCAL_MODULE := ispv4_utils_setpci
LOCAL_MODULE_OWNER := xiaomi
LOCAL_MODULE_CLASS := EXECUTABLES
LOCAL_MODULE_TAGS := optional
LOCAL_SRC_FILES := ../../../vendor/xiaomi/flourite/proprietary/odm/bin/ispv4_utils_setpci
LOCAL_MODULE_PATH := $(TARGET_OUT_ODM)/bin
LOCAL_CHECK_ELF_FILES := false
LOCAL_STRIP_MODULE := false
include $(BUILD_PREBUILT)

# Recovery needs these modules to boot the ADSP before the battery charger
# service can publish its power-supply nodes. They are kept out of
# PRODUCT_COPY_FILES because they are ELF files. Copy the source-built audio
# modules from the vendor_dlkm distribution into the recovery ramdisk.
include $(CLEAR_VARS)
LOCAL_MODULE := flourite_recovery_q6_pdr_dlkm
LOCAL_MODULE_OWNER := xiaomi
LOCAL_MODULE_CLASS := ETC
LOCAL_MODULE_TAGS := optional
LOCAL_PREBUILT_MODULE_FILE := $(FLOURITE_SOURCE_DIST)/vendor_dlkm/q6_pdr_dlkm.ko
LOCAL_MODULE_STEM := q6_pdr_dlkm.ko
LOCAL_MODULE_PATH := $(TARGET_RECOVERY_ROOT_OUT)/vendor/lib/modules
LOCAL_STRIP_MODULE := false
include $(BUILD_PREBUILT)

include $(CLEAR_VARS)
LOCAL_MODULE := flourite_recovery_q6_notifier_dlkm
LOCAL_MODULE_OWNER := xiaomi
LOCAL_MODULE_CLASS := ETC
LOCAL_MODULE_TAGS := optional
LOCAL_PREBUILT_MODULE_FILE := $(FLOURITE_SOURCE_DIST)/vendor_dlkm/q6_notifier_dlkm.ko
LOCAL_MODULE_STEM := q6_notifier_dlkm.ko
LOCAL_MODULE_PATH := $(TARGET_RECOVERY_ROOT_OUT)/vendor/lib/modules
LOCAL_STRIP_MODULE := false
include $(BUILD_PREBUILT)

include $(CLEAR_VARS)
LOCAL_MODULE := flourite_recovery_snd_event_dlkm
LOCAL_MODULE_OWNER := xiaomi
LOCAL_MODULE_CLASS := ETC
LOCAL_MODULE_TAGS := optional
LOCAL_PREBUILT_MODULE_FILE := $(FLOURITE_SOURCE_DIST)/vendor_dlkm/snd_event_dlkm.ko
LOCAL_MODULE_STEM := snd_event_dlkm.ko
LOCAL_MODULE_PATH := $(TARGET_RECOVERY_ROOT_OUT)/vendor/lib/modules
LOCAL_STRIP_MODULE := false
include $(BUILD_PREBUILT)

include $(CLEAR_VARS)
LOCAL_MODULE := flourite_recovery_gpr_dlkm
LOCAL_MODULE_OWNER := xiaomi
LOCAL_MODULE_CLASS := ETC
LOCAL_MODULE_TAGS := optional
LOCAL_PREBUILT_MODULE_FILE := $(FLOURITE_SOURCE_DIST)/vendor_dlkm/gpr_dlkm.ko
LOCAL_MODULE_STEM := gpr_dlkm.ko
LOCAL_MODULE_PATH := $(TARGET_RECOVERY_ROOT_OUT)/vendor/lib/modules
LOCAL_STRIP_MODULE := false
include $(BUILD_PREBUILT)

include $(CLEAR_VARS)
LOCAL_MODULE := flourite_recovery_spf_core_dlkm
LOCAL_MODULE_OWNER := xiaomi
LOCAL_MODULE_CLASS := ETC
LOCAL_MODULE_TAGS := optional
LOCAL_PREBUILT_MODULE_FILE := $(FLOURITE_SOURCE_DIST)/vendor_dlkm/spf_core_dlkm.ko
LOCAL_MODULE_STEM := spf_core_dlkm.ko
LOCAL_MODULE_PATH := $(TARGET_RECOVERY_ROOT_OUT)/vendor/lib/modules
LOCAL_STRIP_MODULE := false
include $(BUILD_PREBUILT)

include $(CLEAR_VARS)
LOCAL_MODULE := flourite_recovery_adsp_loader_dlkm
LOCAL_MODULE_OWNER := xiaomi
LOCAL_MODULE_CLASS := ETC
LOCAL_MODULE_TAGS := optional
LOCAL_PREBUILT_MODULE_FILE := $(FLOURITE_SOURCE_DIST)/vendor_dlkm/adsp_loader_dlkm.ko
LOCAL_MODULE_STEM := adsp_loader_dlkm.ko
LOCAL_MODULE_PATH := $(TARGET_RECOVERY_ROOT_OUT)/vendor/lib/modules
LOCAL_STRIP_MODULE := false
include $(BUILD_PREBUILT)

endif
