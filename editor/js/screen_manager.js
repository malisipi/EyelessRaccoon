window.__er.screen_manager = {
    focus: () => {
        let screen = document.querySelector('.editor-space > .screen');
        if(!!screen?.scrollIntoViewIfNeeded){
            screen.scrollIntoViewIfNeeded();
        } else {
            screen.scrollIntoView();
        };
    }
};

document.addEventListener("DOMContentLoaded", () => {
    window.__er.screen_manager.focus();
    // Some browsers will change scroll after even updating, so a little timeout is a hero atm
    // If browser already updated scroll even before forcing with timeout, this timeout should not affect UX
    setTimeout(() => {
        window.__er.screen_manager.focus();
    }, 250);
});
