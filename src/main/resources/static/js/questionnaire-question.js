// Questionnaire Question Page - Answer Selection
document.addEventListener('DOMContentLoaded', function() {
    document.querySelectorAll('.answer-option input[type="radio"]').forEach(radio => {
        radio.addEventListener('change', function(){
            document.querySelectorAll('.answer-option').forEach(option => {
                option.classList.remove('border-primary');
            });
            if(this.checked) {
                this.closest('.answer-option').classList.add('border-primary');
            }
        });
    });
});

