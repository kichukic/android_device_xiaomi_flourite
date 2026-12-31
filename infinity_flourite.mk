#
# Copyright (C) 2024 The LineageOS Project
#
# SPDX-License-Identifier: Apache-2.0
#

# Inherit from those products. Most specific first.
$(call inherit-product, $(SRC_TARGET_DIR)/product/core_64_bit_only.mk)
$(call inherit-product, $(SRC_TARGET_DIR)/product/full_base_telephony.mk)

INFINITY_MAINTAINER := hijack

# Ships the fingerprint icon and animation packs
TARGET_HAS_UDFPS := true

# Inherit some common Lineage stuff.
$(call inherit-product, vendor/infinity/config/common_full_phone.mk)

# Inherit from flourite device
$(call inherit-product, device/xiaomi/flourite/device.mk)

PRODUCT_NAME := infinity_flourite
PRODUCT_DEVICE := flourite
PRODUCT_MANUFACTURER := Xiaomi
PRODUCT_BRAND := Redmi
PRODUCT_MODEL := 2510ERA8BG

PRODUCT_SYSTEM_NAME := flourite_global
PRODUCT_SYSTEM_DEVICE := flourite

PRODUCT_BUILD_PROP_OVERRIDES += \
    BuildDesc="flourite_global-user 17 CP2A.260605.016 OS4.0.1.0.XPRMIXM release-keys" \
    BuildFingerprint=Redmi/flourite/miproduct:17/CP2A.260605.016/OS4.0.1.0.XPRMIXM:user/release-keys \
    DeviceName=$(PRODUCT_SYSTEM_DEVICE) \
    DeviceProduct=$(PRODUCT_SYSTEM_NAME) \
    SystemDevice=$(PRODUCT_SYSTEM_DEVICE) \
    SystemName=$(PRODUCT_SYSTEM_NAME)

PRODUCT_GMS_CLIENTID_BASE := android-xiaomi
