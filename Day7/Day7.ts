import { readFileSync } from "node:fs";

type Point = [x: bigint, y: bigint];
type Equation = { terms: Map<string, bigint>; value: Point };

function parsePoint(text: string): Point {
    const [x, y] = text.split(",").map(BigInt);
    return [x, y];
}

function addTerm(terms: Map<string, bigint>, name: string, coefficient: bigint) {
    const total = (terms.get(name) ?? 0n) + coefficient;
    if (total === 0n) terms.delete(name);
    else terms.set(name, total);
}

function parseEquations(input: string): Equation[] {
    const equations: Equation[] = [];

    for (const rawLine of input.split("\n")) {
        const line = rawLine.trim();
        if (line === "") continue;

        const [name, rule] = line.split(" is ");
        const terms = new Map([[name, 1n]]);

        // A between B and C becomes 2*A - B - C = (0, 0).
        if (rule.startsWith("between ")) {
            const [first, second] = rule.slice(8).split(" and ");
            addTerm(terms, name, 1n);
            addTerm(terms, first, -1n);
            addTerm(terms, second, -1n);
            equations.push({ terms, value: [0n, 0n] });
        } else if (rule.startsWith("at ")) {
            equations.push({ terms, value: parsePoint(rule.slice(3)) });
        } else {
            const [offset, base] = rule.split(" from ");
            addTerm(terms, base, -1n);
            equations.push({ terms, value: parsePoint(offset) });
        }
    }

    return equations;
}

function gcd(a: bigint, b: bigint): bigint {
    while (b !== 0n) [a, b] = [b, a % b];
    return a < 0n ? -a : a;
}

function cancel(row: Equation, pivotRow: Equation, variable: string) {
    const a = row.terms.get(variable)!;
    const b = pivotRow.terms.get(variable)!;
    const common = gcd(a, b);
    const rowScale = b / common;
    const pivotScale = a / common;

    // Scale to matching coefficients, then subtract. Same math for both axes.
    for (const [name, coefficient] of row.terms) {
        row.terms.set(name, coefficient * rowScale);
    }
    for (const [name, coefficient] of pivotRow.terms) {
        addTerm(row.terms, name, -coefficient * pivotScale);
    }
    row.value = [
        row.value[0] * rowScale - pivotRow.value[0] * pivotScale,
        row.value[1] * rowScale - pivotRow.value[1] * pivotScale,
    ];
}

function formatCoordinate(value: bigint, coefficient: bigint): string {
    if (value % coefficient === 0n) return String(value / coefficient);
    const common = gcd(value, coefficient);
    return String(Number(value / common) / Number(coefficient / common));
}

function locate(target: string, equations: Equation[]): string {
    const pivots = new Map<string, Equation>();

    for (const equation of equations) {
        const row = { terms: new Map(equation.terms), value: equation.value };

        while (row.terms.size > 0) {
            // Cancel names in a fixed order, keeping the one we want until last.
            let variable = target;
            for (const name of row.terms.keys()) {
                if (name !== target && (variable === target || name < variable)) {
                    variable = name;
                }
            }

            if (variable === target) {
                const coefficient = row.terms.get(target)!;
                return row.value.map(value => formatCoordinate(value, coefficient)).join(",");
            }

            const pivotRow = pivots.get(variable);
            if (!pivotRow) {
                pivots.set(variable, row); // Keep one rule we can use to cancel this name later.
                break;
            }
            cancel(row, pivotRow, variable);
        }
    }

    throw new Error(`Could not locate ${target}`);
}

const equations = parseEquations(readFileSync("Input.txt", "utf8"));
console.log(locate("SHOVEL", equations));
if (equations.some(equation => equation.terms.has("X"))) {
    console.log(locate("X", equations));
}
