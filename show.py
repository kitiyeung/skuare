#!/usr/bin/env python3
"""Writes the pictures in a job log (on stdin) to a folder: show.py FOLDER < log"""
import base64
import pathlib
import sys

folder, name, data = pathlib.Path(sys.argv[1]), None, []
folder.mkdir(parents=True, exist_ok=True)
for line in sys.stdin:
	line = line.rstrip("\n").split(" ", 1)[-1]  # without the time
	if line.startswith("-----BEGIN PICTURE "):
		name, data = pathlib.PurePath(line.split(" ", 2)[2]).name, []
	elif line.startswith("-----END PICTURE") and name:
		(folder / f"{name}.jpg").write_bytes(base64.b64decode("".join(data)))
		print(folder / f"{name}.jpg")
		name = None
	elif name:
		data.append(line)
