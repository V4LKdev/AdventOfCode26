package main

import (
	"fmt"
	"log"
	"os"
	"strings"
)

func main() {
	input, err := os.ReadFile("Input.txt")
	if err != nil {
		log.Fatal(err)
	}

	// array of all barcodes
	barcodes := strings.Fields(string(input))

	total := 0
	for _, barcode := range barcodes {
		// determine length for each barcode
		total += fewestInstructions(barcode)
	}

	fmt.Println(total)
	// Task 2: one big barcode, works with the same logic
	fmt.Println(fewestInstructions(strings.Join(barcodes, "")))
}

func fewestInstructions(barcode string) int {
	// Start with only one instruction
	for length := 1; length < len(barcode); length++ {
		if fits(barcode, length) {
			return length // The first one found is automatically the shortest
		}
	}

	return len(barcode) // return full barcode length as always solution
}

func fits(barcode string, length int) bool {
	// one box for each instruction.
	slots := make([]byte, length)

	for i := 0; i < len(barcode); i++ {
		color := barcode[i]

		if color == '?' {
			continue // Printer doesnt care about those
		}

		// the remainder shows which box the printer uses at this position
		// len = 2: 0, 1, 0, 1
		slot := i % length

		// this slot has a color, check if it can print this position
		if slots[slot] != 0 && slots[slot] != color {
			return false
		}
		slots[slot] = color
	}

	return true
}
