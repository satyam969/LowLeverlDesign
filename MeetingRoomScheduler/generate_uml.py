import os
from plantuml import PlantUML

# Path to the PlantUML JAR file (adjust if necessary)
# If plantuml.jar is not found, you might need to specify the path
# or download it to the same directory as this script.
plantuml_jar_path = "plantuml.jar" 

# Check if plantuml.jar exists
if not os.path.exists(plantuml_jar_path):
    print(f"Error: {plantuml_jar_path} not found. Please download it from https://plantuml.com/download and place it in the same directory as this script, or provide the full path.")
else:
    plantuml = PlantUML(jar_path=plantuml_jar_path)

    # Input PlantUML file and output PNG file
    input_puml_file = "MeetingRoomBookingSystem.puml"
    output_png_file = "MeetingRoomBookingSystem.png"

    if os.path.exists(input_puml_file):
        with open(input_puml_file, "r") as f:
            plantuml_code = f.read()

        try:
            # Generate PNG. The PlantUML library will save it to the specified path.
            plantuml.processes(plantuml_code, outfile=output_png_file)
            print(f"Successfully generated {output_png_file}")
        except Exception as e:
            print(f"Error generating UML diagram: {e}")
    else:
        print(f"Error: {input_puml_file} not found.")
