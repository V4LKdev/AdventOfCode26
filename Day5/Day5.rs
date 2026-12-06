use std::{collections::HashSet, fs};

fn press(value: u64, button: &str) -> u64 {
    // Replace every A with B
    if let Some((from, to)) = button.split_once("->") {
        return value.to_string().replace(from, to).parse().unwrap(); // parse to remove leading zeroes
    }

    match button {
        "bksp" => value / 10, // simple int division
        "oct" => format!("{value:o}").parse().unwrap(),

        // Firs char is operation, rest is number
        _ if button.starts_with('*') => value * button[1..].parse::<u64>().unwrap(),
        _ if button.starts_with('/') => value / button[1..].parse::<u64>().unwrap(),
        // Else just append
        _ => format!("{value}{button}").parse().unwrap(),
    }
}

fn solve(buttons: &[&str], max_presses: Option<usize>, max_value: u64) -> u64 {
    let mut seen = HashSet::from([0]); // Stores all discoveries
    let mut frontier = vec![0];        // Fresh explores
    let mut presses = 0;

    while !frontier.is_empty() {
        // One press per round, none -> infinite
        if max_presses == Some(presses) {
            break;
        }

        let mut next = Vec::new();

        for value in frontier {
            for button in buttons {
                let output = press(value, button);

                // if it doesnt fit the display, press does nothing anyways.
                // insert checks for new numbers, then queue it.
                if output <= max_value && seen.insert(output) {
                    next.push(output);
                }
            }
        }

        frontier = next;
        presses += 1;
    }

    // Include all earlier seen rounds.
    seen.into_iter().sum()
}

fn main() {
    let input = fs::read_to_string("Input.txt").unwrap();
    let buttons: Vec<&str> = input
        .split_whitespace()
        .map(|button| button.trim_matches(['[', ']']))
        .collect();

    println!("Part 1: {}", solve(&buttons, Some(3), u64::MAX));
    println!("Part 2: {}", solve(&buttons, None, 9_999));
}