// Questionnaire Start Page - Session Type Selection
document.addEventListener('DOMContentLoaded', function() {
    document.querySelectorAll('.session-type-card input[type="radio"]').forEach(radio => {
        radio.addEventListener('change', function(){
            document.querySelectorAll('.session-type-card').forEach(card => {
                card.classList.remove('border-primary');
            });
            if(this.checked) {
                this.closest('.session-type-card').classList.add('border-primary');
            }
        });
    });
});

