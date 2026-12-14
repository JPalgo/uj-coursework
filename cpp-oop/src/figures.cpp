#include "figures.hpp"

#include <stdexcept>

namespace oop {

Rectangle::Rectangle(int x, int y, int width, int height, char symbol)
    : x_(x), y_(y), width_(width), height_(height), symbol_(symbol) {
    if (width < 0 || height < 0) {
        throw std::invalid_argument("rectangle dimensions must not be negative");
    }
}

void Rectangle::draw(Canvas& canvas) const {
    for (int dy = 0; dy < height_; ++dy) {
        for (int dx = 0; dx < width_; ++dx) {
            canvas.plot(x_ + dx, y_ + dy, symbol_);
        }
    }
}

Square::Square(int x, int y, int side, char symbol) : Rectangle(x, y, side, side, symbol) {}

Triangle::Triangle(int x, int y, int height, char symbol) : x_(x), y_(y), height_(height), symbol_(symbol) {
    if (height < 0) {
        throw std::invalid_argument("triangle height must not be negative");
    }
}

void Triangle::draw(Canvas& canvas) const {
    for (int row = 0; row < height_; ++row) {
        for (int col = 0; col <= row; ++col) {
            canvas.plot(x_ + col, y_ + row, symbol_);
        }
    }
}

Circle::Circle(int cx, int cy, int radius, char symbol) : cx_(cx), cy_(cy), radius_(radius), symbol_(symbol) {
    if (radius < 0) {
        throw std::invalid_argument("circle radius must not be negative");
    }
}

void Circle::draw(Canvas& canvas) const {
    for (int dy = -radius_; dy <= radius_; ++dy) {
        for (int dx = -radius_; dx <= radius_; ++dx) {
            if (dx * dx + dy * dy <= radius_ * radius_) {
                canvas.plot(cx_ + dx, cy_ + dy, symbol_);
            }
        }
    }
}

}  // namespace oop
