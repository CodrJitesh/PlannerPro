# 📱 UI Design Direction — AI Career Guidance App

## 🎯 Design Philosophy

The UI should feel:
- Clean and modern (minimal clutter)
- Soft and approachable (rounded shapes, light colors)
- Structured (clear grouping of content)
- Slightly “premium” but still simple (not over-designed)

Think:
> Google Material + modern EdTech app (like Coursera / Duolingo style softness)

---

## 🎨 Visual Language

### Color Behavior
- Use a **light base UI** (soft grey background)
- Use **white surfaces (cards)** to separate content
- Accent color (teal/blue) is used for:
  - Actions
  - Highlights
  - Active states

Avoid:
- Too many bright colors
- Harsh contrast

---

### Typography Style
- Clear hierarchy:
  - Section Titles → Bold, slightly larger
  - Main Content → Medium weight
  - Supporting Text → Light grey, smaller

Tone:
- Informational, not decorative
- No fancy fonts—keep it system clean

---

## 🧱 Layout System

### Structure Pattern

The entire app follows:

```
Scrollable Vertical Layout
    → Section
        → Card Container
            → Rows / Items
```

---

### Sections

Each screen is divided into **logical sections**:
- User Info
- Settings
- Data
- etc.

Each section:
- Has a **title**
- Followed by a **grouped card**

---

### Cards (Core Building Block)

Cards are used everywhere.

Style:
- White background
- Rounded corners (soft, not sharp)
- Slight elevation/shadow
- Internal padding

Purpose:
- Group related items
- Create visual separation from background

---

## 📋 List Item Pattern (VERY IMPORTANT)

Most of the UI is built using this pattern:

```
[ Icon ]   [ Text Content ]    [ Action ]
```

---

### Icon Style
- Use **Material icons**
- Keep them:
  - Simple
  - Line or filled (but consistent)
- Place icons inside:
  - Soft circular background
  - Light tint of accent color

Icons represent meaning, not decoration.

---

### Text Block

Each item typically has:

- Primary label (what it is)
- Secondary text (description)

Example pattern:
```
Title
Small supporting explanation
```

---

### Right-side Actions

Three types:

1. **Navigation (Chevron >)**
   - Means: opens another screen

2. **Toggle Switch**
   - Means: instant setting change

3. **Value Display**
   - Example:
     - "English"
     - "60%"
     - "4 Plans"

---

## 🔘 Interaction Philosophy

- Everything should feel:
  - Predictable
  - Standard
  - Familiar

Avoid:
- Experimental UI patterns
- Hidden gestures

---

### Clickable Rows
- Entire row is tappable
- Visual feedback on press

---

### Toggles
- Immediate change
- No confirmation

---

### Buttons
- Used sparingly
- Only for important actions (e.g., Logout)

---

## 🧭 Navigation Style

### Top Navigation
- Simple header with:
  - Back arrow
  - Screen title

---

### Bottom Navigation

- Persistent across main screens
- 4–5 tabs max
- Each tab:
  - Icon + label

Active tab:
- Highlighted using accent color

---

## 🧑‍💼 Profile Representation

User identity is shown as:
- Avatar (simple illustration or placeholder)
- Name
- Small contextual info (education, role)

Style:
- Friendly, not formal
- Slightly visual (not text-heavy)

---

## 🧩 Content Grouping Strategy

Group related features like this:

- Settings → all controls together
- Data → saved plans, progress
- About → app information

Each group:
- Independent card
- Clear boundary

---

## 📊 Data Visualization Style

Keep it simple:
- Progress → percentages or bars
- Counts → badges
- No complex charts

---

## 🎯 Component Consistency Rules

These must remain consistent across the app:

- Same card style everywhere
- Same icon style everywhere
- Same spacing rhythm
- Same color usage rules
- Same row structure pattern

---

## 🚫 What to Avoid

- Overcrowded screens
- Too many colors
- Inconsistent icon styles
- Deep nested layouts
- Complex animations

---

## 🧠 Overall Feel

The app should feel like:

> A structured, helpful assistant that presents career guidance clearly,
> not a flashy or entertainment-heavy product.

---

## ✅ Summary

This UI is built using:
- Vertical scrolling layout
- Section-based grouping
- Card containers
- Icon + text + action rows
- Minimal, clean visual system

Focus is on:
- Clarity
- Consistency
- Ease of use
