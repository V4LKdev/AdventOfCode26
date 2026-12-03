# Use up the current color then take next available going backwards.
order = "rvbgyo"
counts = dict.fromkeys(order, 0)

with open("Input.txt", encoding="utf-8") as file:
    for char in file.read():
        if not char.isspace():
            counts[char] += 1

program = "".join(color * counts[color] for color in order)
last_color = program[-1] if program else "r"
final_index = "roygbv".index(last_color)

# Every move wraps except red -> the first non-red color.
# Distance = full laps + final color index.
wraps = len(program)
if final_index != 0:
    wraps -= 1
total = 6 * wraps + final_index

print(f"Rearranged: {program}")
print(f"Max distance: {total}")
