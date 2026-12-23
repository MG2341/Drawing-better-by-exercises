(() => {
    "use strict";

    const WIDTH = 960;
    const HEIGHT = 640;
    const COLORS = {
        background: "#1b1f2a",
        guide: "#505769",
        start: "#53cf87",
        end: "#58a0f0",
        brush: "#f8be4a",
    };

    const canvas = document.getElementById("board");
    const context = canvas.getContext("2d");
    const levelLabel = document.getElementById("level-label");
    const instruction = document.getElementById("instruction");
    const statusText = document.getElementById("status");
    const primaryButton = document.getElementById("primary-button");
    const clearButton = document.getElementById("clear-button");
    const loading = document.getElementById("loading");

    let levels = [];
    let levelIndex = 0;
    let lastResult = null;
    let strokePoints = [];
    let drawing = false;
    let activePointerId = null;
    let submitting = false;
    let errorMessage = "";
    let frameId = 0;

    function currentLevel() {
        return levels[levelIndex];
    }

    function resizeCanvas() {
        const rect = canvas.getBoundingClientRect();
        const dpr = window.devicePixelRatio || 1;
        const width = Math.max(1, Math.round(rect.width * dpr));
        const height = Math.max(1, Math.round(rect.height * dpr));
        if (canvas.width !== width || canvas.height !== height) {
            canvas.width = width;
            canvas.height = height;
        }
        draw();
    }

    function render() {
        if (frameId) {
            return;
        }
        frameId = requestAnimationFrame(() => {
            frameId = 0;
            draw();
        });
    }

    function draw() {
        const scaleX = canvas.width / WIDTH;
        const scaleY = canvas.height / HEIGHT;

        context.setTransform(1, 0, 0, 1, 0, 0);
        context.clearRect(0, 0, canvas.width, canvas.height);
        context.setTransform(scaleX, 0, 0, scaleY, 0, 0);

        context.fillStyle = COLORS.background;
        context.fillRect(0, 0, WIDTH, HEIGHT);

        const level = currentLevel();
        if (!level) {
            return;
        }

        if (level.type === "line" && level.start && level.end) {
            context.strokeStyle = COLORS.guide;
            context.lineWidth = 2;
            context.beginPath();
            context.moveTo(level.start.x, level.start.y);
            context.lineTo(level.end.x, level.end.y);
            context.stroke();
            drawDot(level.start, COLORS.start);
            drawDot(level.end, COLORS.end);
        }

        if (strokePoints.length > 1) {
            context.strokeStyle = COLORS.brush;
            context.lineWidth = 5;
            context.lineCap = "round";
            context.lineJoin = "round";
            context.beginPath();
            context.moveTo(strokePoints[0].x, strokePoints[0].y);
            for (let index = 1; index < strokePoints.length; index += 1) {
                context.lineTo(strokePoints[index].x, strokePoints[index].y);
            }
            context.stroke();
        }
    }

    function drawDot(point, color) {
        context.fillStyle = color;
        context.beginPath();
        context.arc(point.x, point.y, 12, 0, Math.PI * 2);
        context.fill();
    }

    function toLogicalPoint(event) {
        const rect = canvas.getBoundingClientRect();
        return {
            x: ((event.clientX - rect.left) / rect.width) * WIDTH,
            y: ((event.clientY - rect.top) / rect.height) * HEIGHT,
        };
    }

    function updateUi() {
        const level = currentLevel();
        if (!level) {
            return;
        }

        levelLabel.textContent = `Level ${level.number}: ${level.title}`;
        instruction.textContent = level.instruction;

        statusText.classList.remove("is-pass", "is-fail");
        if (submitting) {
            statusText.textContent = "Checking your line...";
        } else if (errorMessage) {
            statusText.classList.add("is-fail");
            statusText.textContent = errorMessage;
        } else if (lastResult) {
            statusText.classList.add(lastResult.passed ? "is-pass" : "is-fail");
            statusText.textContent = `${lastResult.feedback} Score: ${lastResult.score}/100`;
        } else {
            statusText.textContent = "Draw your line, then press Enter.";
        }

        if (submitting) {
            primaryButton.textContent = "Submit";
            primaryButton.disabled = true;
        } else if (lastResult) {
            if (lastResult.passed) {
                primaryButton.textContent = levelIndex < levels.length - 1 ? "Continue" : "Play again";
            } else {
                primaryButton.textContent = "Retry";
            }
            primaryButton.disabled = false;
        } else {
            primaryButton.textContent = "Submit";
            primaryButton.disabled = strokePoints.length < 2;
        }

        clearButton.disabled = submitting || (strokePoints.length === 0 && !lastResult && !errorMessage);
    }

    function stopDrawing() {
        if (activePointerId !== null && canvas.hasPointerCapture(activePointerId)) {
            canvas.releasePointerCapture(activePointerId);
        }
        drawing = false;
        activePointerId = null;
    }

    function clearBoard() {
        stopDrawing();
        strokePoints = [];
        lastResult = null;
        errorMessage = "";
        render();
        updateUi();
    }

    function handleResultAction() {
        if (!lastResult) {
            return;
        }

        if (lastResult.passed) {
            levelIndex = levelIndex < levels.length - 1 ? levelIndex + 1 : 0;
        }
        strokePoints = [];
        lastResult = null;
        errorMessage = "";
        render();
        updateUi();
    }

    async function submitStroke() {
        if (submitting || lastResult || strokePoints.length < 2) {
            return;
        }

        const level = currentLevel();
        if (!level) {
            return;
        }

        submitting = true;
        errorMessage = "";
        updateUi();

        try {
            const response = await fetch("/api/evaluate", {
                method: "POST",
                headers: { "Content-Type": "application/json" },
                body: JSON.stringify({
                    levelNumber: level.number,
                    points: strokePoints,
                }),
            });
            if (!response.ok) {
                throw new Error(`Server returned ${response.status}`);
            }
            lastResult = await response.json();
        } catch (error) {
            console.error(error);
            errorMessage = "Could not evaluate your drawing. Check the server and try again.";
        } finally {
            submitting = false;
            render();
            updateUi();
        }
    }

    function primaryAction() {
        if (submitting) {
            return;
        }
        if (lastResult) {
            handleResultAction();
        } else {
            submitStroke();
        }
    }

    canvas.addEventListener("pointerdown", (event) => {
        if (event.pointerType === "mouse" && event.button !== 0) {
            return;
        }
        if (!levels.length || submitting) {
            return;
        }
        if (lastResult) {
            handleResultAction();
            return;
        }

        event.preventDefault();
        drawing = true;
        activePointerId = event.pointerId;
        try {
            canvas.setPointerCapture(event.pointerId);
        } catch (error) {
            // Pointer capture is best-effort; drawing still works while the pointer is over the canvas.
        }
        strokePoints = [toLogicalPoint(event)];
        errorMessage = "";
        render();
        updateUi();
    });

    canvas.addEventListener("pointermove", (event) => {
        if (!drawing || event.pointerId !== activePointerId) {
            return;
        }
        event.preventDefault();
        strokePoints.push(toLogicalPoint(event));
        render();
    });

    function finishStroke(event) {
        if (!drawing || event.pointerId !== activePointerId) {
            return;
        }
        stopDrawing();
        updateUi();
    }

    canvas.addEventListener("pointerup", finishStroke);
    canvas.addEventListener("pointercancel", finishStroke);
    canvas.addEventListener("lostpointercapture", () => {
        drawing = false;
        activePointerId = null;
        updateUi();
    });

    primaryButton.addEventListener("click", primaryAction);
    clearButton.addEventListener("click", () => {
        if (submitting) {
            return;
        }
        clearBoard();
    });

    window.addEventListener("keydown", (event) => {
        const target = event.target;
        const typing = target instanceof HTMLInputElement
            || target instanceof HTMLTextAreaElement
            || target instanceof HTMLSelectElement;
        if (typing || event.metaKey || event.ctrlKey || event.altKey) {
            return;
        }

        if (event.key === "Enter") {
            if (target instanceof HTMLButtonElement) {
                return;
            }
            event.preventDefault();
            primaryAction();
        } else if (event.key.toLowerCase() === "c") {
            if (submitting) {
                return;
            }
            event.preventDefault();
            clearBoard();
        }
    });

    if (typeof ResizeObserver !== "undefined") {
        new ResizeObserver(resizeCanvas).observe(canvas);
    }
    window.addEventListener("resize", resizeCanvas);

    async function loadLevels() {
        try {
            const response = await fetch("/api/levels");
            if (!response.ok) {
                throw new Error(`Server returned ${response.status}`);
            }
            const data = await response.json();
            if (!Array.isArray(data) || data.length === 0) {
                throw new Error("No levels available.");
            }
            levels = data;
            levelIndex = 0;
            loading.hidden = true;
            updateUi();
            resizeCanvas();
        } catch (error) {
            console.error(error);
            loading.textContent = "Could not load levels. Make sure the server is running, then refresh.";
        }
    }

    resizeCanvas();
    loadLevels();
})();
