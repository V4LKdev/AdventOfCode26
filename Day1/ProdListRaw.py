
Highest: bool = False

# Tuple mit nummer und menge
entries: list[tuple[int, int]] = []


with open("ListInput.txt", "r", encoding="utf-8") as file:
    for line in file:
        cleaned = line.strip()
        if not cleaned:
            continue

        num = int(cleaned)

        for i, (existing_num, count) in enumerate(entries):
            if existing_num == num:
                entries[i] = (existing_num, count + 1)
                break
        else:
            entries.append((num, 1))


entries.sort(key=lambda entry: entry[1], reverse=Highest)

final: int = 1
for num, count in entries[:3]:
    print(f"{num}: {count} occurrences")
    final *= num

print(final)