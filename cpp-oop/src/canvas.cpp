#include "canvas.hpp"

#include <fstream>
#include <ostream>
#include <stdexcept>

namespace oop {

Canvas::Canvas(int width, int height) : width_(width), height_(height) {
    if (width < 1 || height < 1) {
        throw std::invalid_argument("canvas dimensions must be positive");
    }
}

void Canvas::save(const std::string& path) const {
    std::ofstream file(path, std::ios::binary);
    if (!file) {
        throw std::runtime_error("cannot open '" + path + "' for writing");
    }
    render(file);
    file.flush();
    if (!file) {
        throw std::runtime_error("error while writing '" + path + "'");
    }
}

AsciiCanvas::AsciiCanvas(int width, int height, char fill)
    : Canvas(width, height), rows_(static_cast<std::size_t>(height), std::string(static_cast<std::size_t>(width), fill)) {}

void AsciiCanvas::plot(int x, int y, char symbol) {
    if (contains(x, y)) {
        rows_[static_cast<std::size_t>(y)][static_cast<std::size_t>(x)] = symbol;
    }
}

char AsciiCanvas::at(int x, int y) const {
    if (!contains(x, y)) {
        throw std::out_of_range("cell outside the canvas");
    }
    return rows_[static_cast<std::size_t>(y)][static_cast<std::size_t>(x)];
}

void AsciiCanvas::render(std::ostream& out) const {
    const std::string border = "|" + std::string(static_cast<std::size_t>(width()), '=') + "|\n";
    out << border;
    for (const std::string& row : rows_) {
        out << '|' << row << "|\n";
    }
    out << border;
}

}  // namespace oop
