cmake_minimum_required(VERSION 3.22.1)

project(yourstatusdiscord_jni LANGUAGES CXX)

find_package(discord_partner_sdk REQUIRED CONFIG)

add_library(
    yourstatusdiscord_jni
    SHARED
    discord_jni.cpp
)

target_compile_features(yourstatusdiscord_jni PRIVATE cxx_std_17)

target_link_libraries(
    yourstatusdiscord_jni
    PRIVATE
    discord_partner_sdk::discord_partner_sdk
    log
)
