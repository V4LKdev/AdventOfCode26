#include <stdio.h>
#include <stdlib.h>

int counts[1000];

int compare(const void *a, const void *b)
{
    return counts[*(const int *)b] - counts[*(const int *)a];
}

int main(void)
{
    FILE *file = fopen("ListInput.txt", "r");
    if (!file) return 1;

    int n, size = 0, nums[1000];

    while (fscanf(file, "%d", &n) == 1) {
        if (n < 0 || n >= 1000) {
            fclose(file);
            return 1;
        }

        if (counts[n]++ == 0)
            nums[size++] = n;
    }

    fclose(file);

    if (size < 3) return 1;

    qsort(nums, size, sizeof(int), compare);

    printf("%d\n", nums[0] * nums[1] * nums[2]);
    printf("%d\n", nums[size-1] * nums[size-2] * nums[size-3]);
}