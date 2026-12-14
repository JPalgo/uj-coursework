#pragma once

#include <iosfwd>
#include <string>
#include <vector>

namespace oop {

/// Abstract drawing surface. Figures only ever talk to this interface, so a new output
/// medium (ASCII file, image, test double, ...) is a new subclass and nothing else changes.
class Canvas {
public:
    Canvas(int width, int height);
    virtual ~Canvas() = default;

    Canvas(const Canvas&) = default;
    Canvas& operator=(const Canvas&) = default;

    int width() const { return width_; }
    int height() const { return height_; }

    /// Puts `symbol` at column `x`, row `y` (origin top-left). Out-of-range cells are clipped silently.
    virtual void plot(int x, int y, char symbol) = 0;

    /// Writes the finished picture to `out`.
    virtual void render(std::ostream& out) const = 0;

    /// Renders to a file; throws std::runtime_error if the file cannot be written.
    void save(const std::string& path) const;

    bool contains(int x, int y) const { return x >= 0 && y >= 0 && x < width_ && y < height_; }

private:
    int width_;
    int height_;
};

/// Canvas backed by a character grid, rendered inside a simple frame:
///
///     |==========|
///     |   ##     |
///     |==========|
class AsciiCanvas : public Canvas {
public:
    AsciiCanvas(int width, int height, char fill = ' ');

    void plot(int x, int y, char symbol) override;
    void render(std::ostream& out) const override;

    /// Character currently at (x, y); throws std::out_of_range outside the canvas.
    char at(int x, int y) const;

private:
    std::vector<std::string> rows_;
};

}  // namespace oop
