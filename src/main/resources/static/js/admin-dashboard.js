const data = window.frequencyByTime;
const labels = data.map(d => d[0]);
const complexValues = data.map(d => d[1]);
const nonComplexValues = data.map(d => d[2]);

document.addEventListener("DOMContentLoaded", () => {
    new Chart(document.getElementsByClassName('frequency-graph').item(0), {
        type: 'bar',
        data: {
            labels: labels,
            datasets: [
                {
                    label: 'Complex Cases',
                    data: complexValues,
                    backgroundColor: 'steelblue'
                },
                {
                    label: 'Non-complex Cases',
                    data: nonComplexValues,
                    backgroundColor: 'orange'
                }
            ]
        },
        options: {
            responsive: true,
            scales: {
                x: {
                    stacked: true,
                    title: {
                        display: true,
                        text: 'Day'
                    }
                },
                y: {
                    stacked: true,
                    title: {
                        display: true,
                        text: 'Frequency'
                    }
                }
            }
        }
    });
});


document.addEventListener("input", (event) => {
    if(event.target.id === "intensity-type-toggle") {
        if(event.target.checked) {
            window.heatLayer.setLatLngs(window.referralIntensityPoints.map(p => [
                p.first.latitude,
                p.first.longitude,
                p.second * 200
            ]));
        } else {
            window.heatLayer.setLatLngs(window.intensityPoints.map(p => [
                p.first.latitude,
                p.first.longitude,
                p.second * 200
            ]));
        }
    }
});