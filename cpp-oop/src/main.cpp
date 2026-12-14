// canvas_demo <scene-file> [output-file]
//
// Reads a scene description (see scene.hpp), draws it on an ASCII canvas and either prints the picture
// or saves it to a file.
#include <fstream>
#include <iostream>
#include <stdexcept>

#include "scene.hpp"

int main(int argc, char** argv) {
    if (argc < 2 || argc > 3) {
        std::cerr << "usage: " << argv[0] << " <scene-file> [output-file]\n";
        return 2;
    }

    try {
        std::ifstream input(argv[1]);
        if (!input) {
            throw std::runtime_error(std::string("cannot open scene file '") + argv[1] + "'");
        }
        const oop::Scene scene = oop::Scene::parse(input);
        const oop::AsciiCanvas canvas = scene.toAscii();

        if (argc == 3) {
            canvas.save(argv[2]);
            std::cout << "wrote " << scene.figures().size() << " figure(s) to " << argv[2] << '\n';
        } else {
            canvas.render(std::cout);
        }
    } catch (const std::exception& e) {
        std::cerr << "error: " << e.what() << '\n';
        return 1;
    }
    return 0;
}
