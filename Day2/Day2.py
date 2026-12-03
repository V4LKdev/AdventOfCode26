# r = 0
# o = 1
# y = 2
# g = 3
# b = 4
# v = 5
# r = 6 / 0
# Mod 6

color_index = {color: index for index, color in enumerate("roygbv")}
total = 0
current_color = 0

with open("Input.txt", encoding="utf-8") as file:
    for char in file.read():
        if char.isspace():
            continue

        target = color_index[char]
        total += (target - current_color) % 6 or 6
        current_color = target

print(total)
