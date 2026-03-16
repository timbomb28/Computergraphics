input_file = "SpaceshipCG.obj"
output_file = "SpaceshipCG_fixed.obj"

with open(input_file, "r") as f_in, open(output_file, "w") as f_out:
    for line in f_in:
        # Ersetze 'nan' durch '0.0' (case-insensitive)
        fixed_line = line.replace("nan", "0.0").replace("NaN", "0.0")
        f_out.write(fixed_line)

print(f"Fertig! Neue Datei: {output_file}")