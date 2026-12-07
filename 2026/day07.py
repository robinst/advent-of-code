#!/usr/bin/env -S uv run --script
# /// script
# requires-python = ">=3.13"
# dependencies = [
#     "z3-solver>=4.15.4.0",
# ]
# ///

import re
from z3 import *

is_at = r" is at (\d+),(\d+)"
is_from = r" is ([-+\d]+),([-+\d]+) from (\w+)"
is_between = r" is between (\w+) and (\w+)"

def solve(input):
    s = Solver()
    have_x = False
    for line in input.strip().splitlines():
        name, rest = line.split(" is ")
        if name == "X":
            have_x = True
        x = Real(f'{name}_x')
        y = Real(f'{name}_y')
        if "is at" in line:
            match = re.search(is_at, line)
            coords = int(match.group(1)), int(match.group(2))
            s.add(x == coords[0])
            s.add(y == coords[1])
        elif "is between" in line:
            match = re.search(is_between, line)
            a = match.group(1)
            b = match.group(2)
            ax = Real(f'{a}_x')
            ay = Real(f'{a}_y')
            bx = Real(f'{b}_x')
            by = Real(f'{b}_y')
            s.add(x == (ax + bx) / 2)
            s.add(y == (ay + by) / 2)
        else:
            match = re.search(is_from, line)
            dx = int(match.group(1))
            dy = int(match.group(2))
            o = match.group(3)
            ox = Real(f'{o}_x')
            oy = Real(f'{o}_y')
            s.add(x == ox + dx)
            s.add(y == oy + dy)

    print(s.check())
    m = s.model()
    x = m[Real('SHOVEL_x')]
    y = m[Real('SHOVEL_y')]
    print(f'SHOVEL: {x},{y}')

    if have_x:
        var_x = Real('X_x')
        var_y = Real('X_y')
        x = m[var_x]
        y = m[var_y]
        print(f'X: {x},{y}')

        s.add(Or(var_x != x, var_y != y))
        if s.check() == sat:
            print("More solutions found, e.g.:")
            x = m[var_x]
            y = m[var_y]
            print(f'X: {x},{y}')

example = """
A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B
"""

solve(example)

with open('src/test/resources/day07.txt') as file:
    solve(file.read())
