
from collections import Counter
from math import prod

with open("ListInput.txt") as file:
    numbers = Counter(map(int, file.read().split()))

counts = Counter(numbers)
entries = counts.most_common()

print(entries)

# 3 most frequent
solution1 = prod(num for num, count in entries[:3])

# 3 least frequent
solution2 = prod(num for num, count2 in entries[-3:])

print("Solution1:", solution1)
print("Solution2:", solution2)