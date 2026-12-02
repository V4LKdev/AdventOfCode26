cmake_minimum_required(VERSION 3.20)
project(AdventOfCode26 LANGUAGES C)

set(CMAKE_RUNTIME_OUTPUT_DIRECTORY "${CMAKE_BINARY_DIR}/bin")

add_executable(day1_prod_list Day1/ProdList.c)
set_target_properties(day1_prod_list PROPERTIES
    C_STANDARD 17
    C_STANDARD_REQUIRED ON
    C_EXTENSIONS OFF
)
