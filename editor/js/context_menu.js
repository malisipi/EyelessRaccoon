document.body.addEventListener("contextmenu", (event) => {
    let context_menu = document.querySelector(".context-menu");
    context_menu.style.setProperty("--x", event.clientX + "px");
    context_menu.style.setProperty("--y", event.clientY + "px");
    context_menu.style.display = "unset";
    document.addEventListener("click", () => {
        context_menu.style.display = "";
    }, {once:true});
})
