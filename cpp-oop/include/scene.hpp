#pragma once

#include <iosfwd>
#include <memory>
#include <vector>

#include "canvas.hpp"
#include "figures.hpp"

namespace oop {

/// A canvas description plus the figures to draw, loaded from a small text format:
///
///     # comment
///     canvas  <width> <height> [fill-char]
///     square  <x> <y> <side> <symbol>
///     rectangle <x> <y> <width> <height> <symbol>
///     triangle  <x> <y> <height> <symbol>
///     circle    <cx> <cy> <radius> <symbol>
///
/// Figures are drawn in file order, so later ones overpaint earlier ones.
class Scene {
public:
    /// Parses a scene; throws std::runtime_error ("line N: ...") on malformed input.
    static Scene parse(std::istream& in);

    int width() const { return width_; }
    int height() const { return height_; }
    char fill() const { return fill_; }
    const std::vector<std::unique_ptr<Figure>>& figures() const { return figures_; }

    /// Draws every figure onto `canvas`.
    void drawOn(Canvas& canvas) const;

    /// Convenience: creates an AsciiCanvas of the scene's size and draws on it.
    AsciiCanvas toAscii() const;

private:
    int width_ = 0;
    int height_ = 0;
    char fill_ = ' ';
    std::vector<std::unique_ptr<Figure>> figures_;
};

}  // namespace oop
