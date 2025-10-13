### Andrew Crowe
### October 12, 2025
### CS 351L-001


# Project 3 - Scrabble

See Design Description document for object and algorithm design breakdown.

## Word Validation and Scoring Program

This is a command line program that can be run using `java -jar scorechecker.jar sowpods.txt` where sowpods.txt can be any dictionary text file located in the same directory as the jar. It accepts board configurations from standard input and supports Scrabble boards of sizes 7x7, 15x15, and 21x21. 

The program is designed to accept two board configurations back to back such that the boards are identical except for new tiles that have been placed on the second board. The program will then determine whether those two boards match, whether the new tiles constitute a legal play based on Scrabble rules, and it will score legal plays. 

### Known Issues

No known critical issues at this time. This program passes all provided example test cases.


## Word Solver

This is a command line program that can be run using `java -jar solver.jar sowpods.txt` where sowpods.txt can be any dictionary text file located in the same directory as the jar. It accepts a single board configuration and a series of letters that represents the computer's current tray of tiles. These are taken from standard input and the program determines the highest scoring legal play the computer can make based on the board configuration and the tiles in its tray. It will then output the highest scoring word, its score, and the board with that play on it.

### Known Issues

The solver does not have logic for handling wildcard tiles. It does not always pick the correct word to play and it does not always make legal plays. The backtracking algorithm is not capable of playing certain configurations, such as playing "tinpot" based on a "p" that already exists on the board. Essentially, the algorithm fails to produce any word where sandwiching an existing tile between both a prefix and a suffix is necessary to create that word. The program should be able to handle any test case without crashing though.


## Scrabble Game

Unfortunately there is no completed Scrabble game. There is no GUI and no logic for a standard game loop with a human and computer player.



