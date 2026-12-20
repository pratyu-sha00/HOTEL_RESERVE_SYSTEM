document.addEventListener("DOMContentLoaded", () => {
    const today = new Date();
    const localToday = new Date(today.getTime() - today.getTimezoneOffset() * 60000)
        .toISOString()
        .slice(0, 10);

    document.querySelectorAll("form").forEach((form) => {
        const checkIn = form.querySelector('[name="checkInDate"], [name="checkIn"]');
        const checkOut = form.querySelector('[name="checkOutDate"], [name="checkOut"]');

        if (!checkIn || !checkOut) {
            return;
        }

        checkIn.min = localToday;
        const updateCheckOutMinimum = () => {
            if (!checkIn.value) {
                checkOut.min = localToday;
                return;
            }

            const nextDay = new Date(`${checkIn.value}T00:00:00`);
            nextDay.setDate(nextDay.getDate() + 1);
            checkOut.min = [
                nextDay.getFullYear(),
                String(nextDay.getMonth() + 1).padStart(2, "0"),
                String(nextDay.getDate()).padStart(2, "0")
            ].join("-");

            if (checkOut.value && checkOut.value < checkOut.min) {
                checkOut.value = "";
            }
        };

        checkIn.addEventListener("change", updateCheckOutMinimum);
        updateCheckOutMinimum();
    });
});
