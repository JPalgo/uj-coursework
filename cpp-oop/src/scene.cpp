#include "scene.hpp"

#include <istream>
#include <sstream>
#include <stdexcept>
#include <string>

namespace oop {

namespace {

[[noreturn]] void fail(int line, const std::string& message) {
    throw std::runtime_error("line " + std::to_string(line) + ": " + message);
}

int readInt(std::istringstream& words, int line, const char* what) {
    int value = 0;
    if (!(words >> value)) {
        fail(line, std::string("expected integer for ") + what);
    }
    return value;
}

char readSymbol(std::istringstream& words, int line) {
    std::string symbol;
    if (!(words >> symbol) || symbol.size() != 1) {
        fail(line, "expected a single-character symbol");
    }
    return symbol[0];
}

void expectEnd(std::istringstream& words, int line) {
    std::string extra;
    if (words >> extra) {
        fail(line, "unexpected trailing text '" + extra + "'");
    }
}

}  // namespace

Scene Scene::parse(std::istream& in) {
    Scene scene;
    bool haveCanvas = false;
    std::string text;
    int line = 0;

    while (std::getline(in, text)) {
        ++line;
        const auto hash = text.find('#');
        // '#' starts a comment only at the beginning of a line; elsewhere it may be a figure symbol.
        if (hash != std::string::npos && text.find_first_not_of(" \t\r") == hash) {
            continue;
        }
        std::istringstream words(text);
        std::string command;
        if (!(words >> command)) {
            continue;  // blank line
        }

        try {
            if (command == "canvas") {
                if (haveCanvas) {
                    fail(line, "canvas declared twice");
                }
                scene.width_ = readInt(words, line, "width");
                scene.height_ = readInt(words, line, "height");
                if (scene.width_ < 1 || scene.height_ < 1) {
                    fail(line, "canvas dimensions must be positive");
                }
                std::string fill;
                if (words >> fill) {
                    if (fill.size() != 1) {
                        fail(line, "fill must be a single character");
                    }
                    scene.fill_ = fill[0];
                }
                haveCanvas = true;
            } else if (!haveCanvas) {
                fail(line, "the canvas line must come first");
            } else if (command == "square") {
                int x = readInt(words, line, "x");
                int y = readInt(words, line, "y");
                int side = readInt(words, line, "side");
                scene.figures_.push_back(std::make_unique<Square>(x, y, side, readSymbol(words, line)));
            } else if (command == "rectangle") {
                int x = readInt(words, line, "x");
                int y = readInt(words, line, "y");
                int w = readInt(words, line, "width");
                int h = readInt(words, line, "height");
                scene.figures_.push_back(std::make_unique<Rectangle>(x, y, w, h, readSymbol(words, line)));
            } else if (command == "triangle") {
                int x = readInt(words, line, "x");
                int y = readInt(words, line, "y");
                int h = readInt(words, line, "height");
                scene.figures_.push_back(std::make_unique<Triangle>(x, y, h, readSymbol(words, line)));
            } else if (command == "circle") {
                int cx = readInt(words, line, "cx");
                int cy = readInt(words, line, "cy");
                int r = readInt(words, line, "radius");
                scene.figures_.push_back(std::make_unique<Circle>(cx, cy, r, readSymbol(words, line)));
            } else {
                fail(line, "unknown command '" + command + "'");
            }
            expectEnd(words, line);
        } catch (const std::invalid_argument& e) {
            fail(line, e.what());
        }
    }

    if (!haveCanvas) {
        throw std::runtime_error("scene has no canvas line");
    }
    return scene;
}

void Scene::drawOn(Canvas& canvas) const {
    for (const auto& figure : figures_) {
        figure->draw(canvas);
    }
}

AsciiCanvas Scene::toAscii() const {
    AsciiCanvas canvas(width_, height_, fill_);
    drawOn(canvas);
    return canvas;
}

}  // namespace oop
