/**
 * CMPE 250 Project 1 - Nightpass Survivor Card Game
 *
 * This skeleton provides file I/O infrastructure. Implement your game logic
 * as you wish. There are some import that is suggested to use written below.
 * You can use them freely and create as manys classes as you want. However,
 * you cannot import any other java.util packages with data structures, you
 * need to implement them yourself. For other imports, ask through Moodle before
 * using.
 *
 * TESTING YOUR SOLUTION:
 * ======================
 *
 * Use the Python test runner for automated testing:
 *
 * python test_runner.py              # Test all cases
 * python test_runner.py --type type1 # Test only type1
 * python test_runner.py --type type2 # Test only type2
 * python test_runner.py --verbose    # Show detailed diffs
 * python test_runner.py --benchmark  # Performance testing (no comparison)
 *
 * Flags can be combined, e.g.:
 * python test_runner.py -bv              # benchmark + verbose
 * python test_runner.py -bv --type type1 # benchmark + verbose + type1
 * python test_runner.py -b --type type2  # benchmark + type2
 *
 * MANUAL TESTING (For Individual Runs):
 * ======================================
 *
 * 1. Compile: cd src/ && javac *.java
 * 2. Run: java Main ../testcase_inputs/test.txt ../output/test.txt
 * 3. Compare output with expected results
 *
 * PROJECT STRUCTURE:
 * ==================
 *
 * project_root/
 * ├── src/                     # Your Java files (Main.java, etc.)
 * ├── testcase_inputs/         # Input test files
 * ├── testcase_outputs/        # Expected output files
 * ├── output/                  # Generated outputs (auto-created)
 * └── test_runner.py           # Automated test runner
 *
 * REQUIREMENTS:
 * =============
 * - Java SDK 8+ (javac, java commands)
 * - Python 3.6+ (for test runner)
 *
 * @author CMPE250 Student (replace with your name)
 */

import java.io.*;
import java.util.ArrayList;
import java.math.*;

public class Main {
    public static void main(String[] args) {
        // Check command line arguments
        if (args.length < 2) {
            System.out.println("Usage: java Main <input_file> <output_file>");
            System.out.println("Example: java Main ../testcase_inputs/test.txt ../output/test.txt");
            return;
        }

        String inFile = args[0];
        String outFile = args[1];

        BufferedReader br = null;
        BufferedWriter bw = null;

        try {
            // Initialize file reader and writer
            br = new BufferedReader(new FileReader(inFile));
            bw = new BufferedWriter(new FileWriter(outFile));

            // Create game instance - you need to implement the Game class
            Game game = new Game();

            String line;
            // Process commands line by line
            while ((line = br.readLine()) != null) {
                String[] sentence = line.trim().split(" ");

                // Skip empty lines
                if (sentence.length == 0 || sentence[0].isEmpty()) continue;

                String command = sentence[0];
                String out = "";

                switch (command) {
                    case "draw_card": {
                        String name = sentence[1];
                        int att = Integer.parseInt(sentence[2]);
                        int hp = Integer.parseInt(sentence[3]);
                        out = game.drawCard(name, att, hp);
                        break;
                    }
                    case "battle": {
                        int att = Integer.parseInt(sentence[1]);
                        int hp = Integer.parseInt(sentence[2]);
                        if (sentence.length >= 4) {
                            int heal = Integer.parseInt(sentence[3]);
                            out = game.battle(att, hp, heal);
                        } else {
                            out = game.battle(att, hp);
                        }
                        break;
                    }
                    case "find_winning": {
                        out = game.findWinner();
                        break;
                    }
                    case "deck_count": {
                        out = game.deckCount();
                        break;
                    }
                    case "discard_pile_count": {
                        out = game.discardCount();
                        break;
                    }
                    case "steal_card": {
                        int att = Integer.parseInt(sentence[1]);
                        int hp = Integer.parseInt(sentence[2]);
                        out = game.steal(att, hp);
                        break;
                    }
                    default: {
                        System.out.println("Invalid command: " + command);
                        return;
                    }
                }

                // Write output with newline
                bw.write(out + "\n");
            }

            System.out.println("end");


            // After I changed the scanner class with buffered reader I added this block to cath errors
        } catch (FileNotFoundException e) {
            System.out.println("Input file not found: " + inFile);
            e.printStackTrace();
        } catch (IOException e) {
            System.out.println("I/O error occurred");
            e.printStackTrace();
        } catch (Exception e) {
            System.out.println("Error processing commands: " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Clean up resources in finally block to ensure they're always closed
            try {
                if (bw != null) {
                    bw.close();
                }
            } catch (IOException e) {
                System.out.println("Error closing writer");
                e.printStackTrace();
            }

            try {
                if (br != null) {
                    br.close();
                }
            } catch (IOException e) {
                System.out.println("Error closing reader");
                e.printStackTrace();
            }
        }
    }
}