document.addEventListener("DOMContentLoaded", () => {
    document.querySelectorAll("[data-ratings-carousel]").forEach((carousel) => {
        const viewport = carousel.querySelector(".ratings-viewport");
        const marquee = carousel.querySelector(".ratings-marquee");
        const firstTrack = carousel.querySelector(".ratings-track");
        const toggleButton = carousel.querySelector("[data-ratings-action='toggle']");
        const previousButton = carousel.querySelector("[data-ratings-action='previous']");
        const nextButton = carousel.querySelector("[data-ratings-action='next']");
        const reducedMotion = window.matchMedia("(prefers-reduced-motion: reduce)");

        if (!viewport || !marquee || !firstTrack || !toggleButton || !previousButton || !nextButton) {
            return;
        }

        const toggleIcon = toggleButton.querySelector("i");
        const toggleLabel = toggleButton.querySelector("[data-ratings-toggle-label]");
        if (!toggleIcon || !toggleLabel || !previousButton || !nextButton) {
            return;
        }

        const slides = Array.from(firstTrack.querySelectorAll(".rating-slide"));
        let currentIndex = 0;
        let manuallyPositioned = false;

        const isEnglish = document.documentElement.lang === "es";
        const labels = {
            pause: isEnglish ? "Pausar testimonios" : "Pause testimonials",
            play: isEnglish ? "Reproducir testimonios" : "Play testimonials"
        };

        const setToggleState = (paused) => {
            carousel.classList.toggle("is-paused", paused);
            toggleButton.setAttribute("aria-pressed", String(paused));
            toggleButton.setAttribute("aria-label", paused ? labels.play : labels.pause);
            toggleIcon.className = paused ? "bi bi-play-fill" : "bi bi-pause-fill";
            toggleLabel.textContent = paused ? labels.play : labels.pause;
        };

        const setTemporaryPause = (paused) => {
            carousel.classList.toggle("is-temporarily-paused", paused);
        };

        const slideDistance = () => {
            if (slides.length === 0) {
                return 0;
            }
            const slideStyle = window.getComputedStyle(slides[0]);
            const trackStyle = window.getComputedStyle(firstTrack);
            return slides[0].getBoundingClientRect().width
                + parseFloat(trackStyle.columnGap || slideStyle.marginRight || "0");
        };

        const moveTo = (index) => {
            if (slides.length === 0) {
                return;
            }
            currentIndex = (index + slides.length) % slides.length;
            manuallyPositioned = true;
            carousel.classList.add("is-manual");
            carousel.classList.remove("is-paused");
            marquee.style.transform = `translateX(-${currentIndex * slideDistance()}px)`;
        };

        toggleButton.addEventListener("click", () => {
            if (manuallyPositioned) {
                manuallyPositioned = false;
                currentIndex = 0;
                marquee.style.transform = "";
                carousel.classList.remove("is-manual");
            }
            setToggleState(!carousel.classList.contains("is-paused"));
        });

        previousButton.addEventListener("click", () => moveTo(currentIndex - 1));
        nextButton.addEventListener("click", () => moveTo(currentIndex + 1));

        viewport.addEventListener("mouseenter", () => setTemporaryPause(true));
        viewport.addEventListener("mouseleave", () => setTemporaryPause(false));
        viewport.addEventListener("focusin", () => setTemporaryPause(true));
        viewport.addEventListener("focusout", (event) => {
            if (!viewport.contains(event.relatedTarget)) {
                setTemporaryPause(false);
            }
        });

        reducedMotion.addEventListener("change", () => {
            if (reducedMotion.matches) {
                carousel.classList.add("is-paused");
                setToggleState(true);
            }
        });

        if (reducedMotion.matches) {
            setToggleState(true);
        }

        window.addEventListener("resize", () => {
            if (manuallyPositioned) {
                marquee.style.transform = `translateX(-${currentIndex * slideDistance()}px)`;
            }
        });
    });
});
