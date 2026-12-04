#include <cstdint>
#include <iostream>
#include <fstream>
#include <vector>

std::uint64_t count_squares(const std::vector<std::string>& grid) {

    std::uint64_t squares = 0;
    const auto rows = grid.size();
    const auto cols = grid.front().size();

    for (std::size_t row = 0; row + 1 < rows; ++row) {
        for (std::size_t col = 0; col + 1 < cols; ++col) {
            if (grid[row][col] != '#') {
                continue;
            }

            // Task 1
            // for (std::size_t step = 1; row + step < rows && col + step < cols; ++step) {
            //
            //     const auto bottom = row + step;
            //     const auto right = col + step;
            //
            //     if (grid[row][right] == '#' &&
            //         grid[bottom][col] == '#' &&
            //         grid[bottom][right] == '#') {
            //         ++squares;
            //         }
            // }

            for (std::size_t down = 0; down <= col && row + down + 1 < rows; ++down) {
                for (std::size_t right = 1; row + down + right < rows && col + right < cols; ++right) {

                    // A: row, col
                    // B: row + down, col + right
                    // C: row + down + right, col + right - down
                    // D: row + right, col - down
                    /**
                     *    A.....
                     *    ....B.
                     *    ......
                     *    ......
                     *   D......
                     *    ...C..
                     */

                    const char b = grid[row + down][col + right];
                    const char c = grid[row + down + right][col + right - down];
                    const char d = grid[row + right][col - down];

                    if (b == '#' && c == '#' && d == '#') {
                        ++squares;
                    }
                }
            }
        }
    }
    return squares;
}


int main() {
    std::ifstream input("Input.txt");
    if (!input) {
        std::cerr << "Could not open the file\n";
        return 1;
    }

    std::vector<std::string> grid;
    std::string row;
    while (std::getline(input, row)) {
        grid.push_back(row);
    }

    std::cout << count_squares(grid) << "\n";
}