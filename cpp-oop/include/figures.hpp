#pragma once

#include <string>

#include "canvas.hpp"

namespace oop {

/// A shape that knows how to draw itself onto any Canvas.
class Figure {
public:
    virtual ~Figure() = default;

    /// Draws the figure; parts outside the canvas are clipped.
    virtual void draw(Canvas& canvas) const = 0;

    /// Short human-readable name, e.g. "rectangle".
    virtual std::string name() const = 0;
};

/// Filled axis-aligned rectangle whose top-left corner is (x, y).
class Rectangle : public Figure {
public:
    Rectangle(int x, int y, int width, int height, char symbol);

    void draw(Canvas& canvas) const override;
    std::string name() const override { return "rectangle"; }

private:
    int x_, y_, width_, height_;
    char symbol_;
};

/// A rectangle with equal sides.
class Square : public Rectangle {
public:
    Square(int x, int y, int side, char symbol);

    std::string name() const override { return "square"; }
};

/// Filled right triangle with the right angle at the bottom-left: row k (from the top) has k + 1 symbols.
/// (x, y) is the top-left corner of the bounding box.
class Triangle : public Figure {
public:
    Triangle(int x, int y, int height, char symbol);

    void draw(Canvas& canvas) const override;
    std::string name() const override { return "triangle"; }

private:
    int x_, y_, height_;
    char symbol_;
};

/// Filled circle with centre (cx, cy) and the given radius.
class Circle : public Figure {
public:
    Circle(int cx, int cy, int radius, char symbol);

    void draw(Canvas& canvas) const override;
    std::string name() const override { return "circle"; }

private:
    int cx_, cy_, radius_;
    char symbol_;
};

}  // namespace oop
