document.addEventListener("DOMContentLoaded", function () {
  // 1. 총 공부시간 차트 렌더링
  const totalChartElement = document.querySelector("#total-chart");
  const progressElement = document.getElementById("progressData");

  const totalSuccessRate = progressElement.dataset.totalSuccessRate;
    
  if (totalChartElement) {
    const totalOptions = {
      series: [totalSuccessRate], // 진행률 설정
      chart: {
        type: 'radialBar',
        offsetY: -10,
        sparkline: { enabled: true }
      },
      plotOptions: {
        radialBar: {
          hollow: { size: '70%' },
          startAngle: -90,
          endAngle: 90,
          track: {
            background: "#e7e7e7",
            strokeWidth: '70%'
          },
          dataLabels: {
            name: { show: false },
            value: { show: false }
          }
        }
      },
      fill: {
        colors: ['#6C25DE']
      }
    };
    const totalChart = new ApexCharts(totalChartElement, totalOptions);
    totalChart.render();
  }

  // 2. 하루 공부시간 차트 렌더링
  const urlParams = new URLSearchParams(window.location.search);
  const challenge_id = urlParams.get("challenge_id");

  // 세션에서 user_id 가져오기
  fetch("/api/challenge/getUserIdFromSession")
    .then((response) => response.json())
    .then((sessionData) => {
      if (sessionData.result !== "success") {
        return;
      }

      const user_id = sessionData.data.id; // 세션에서 가져온 user_id

      //  user_id와 challenge_id를 기반으로 resultDetail 호출
      fetch(`/api/challenge/resultDetail?challenge_id=${challenge_id}&user_id=${user_id}`)
        .then((response) => response.json())
        .then((data) => {
          if (data.result !== "success") return;

          // 데이터 추출
          const myProgress = data.data.myProgress;
          const totalDays = myProgress.total_days;
          const dailyRates = myProgress.daily_success_rates || [];

          // 기존 차트 삭제 후 새로운 UI 추가
          const dailyChartElement = document.querySelector("#daily-chart");
          if (dailyChartElement) {
            dailyChartElement.replaceChildren(); // 기존 요소 제거

            let rowContainer = document.createElement("div");
            rowContainer.classList.add("row-container");
            dailyChartElement.appendChild(rowContainer);

            for (let i = 0; i < totalDays; i++) {
              // 5일 단위
              if(i % 5 === 0 && i !== 0) {
                rowContainer = document.createElement("div");
                rowContainer.classList.add("row-container");
                dailyChartElement.appendChild(rowContainer);
              }
              const stepContainer = document.createElement("div");
              stepContainer.classList.add("step-container");

              const step = document.createElement("div");
              step.classList.add("circle");

              if (dailyRates[i] && dailyRates[i] >= 100) {
                step.classList.add("active");

                // 체크 아이콘 추가 (✔)
                const checkIcon = document.createElement("span");
                checkIcon.innerText = "✔";
                checkIcon.classList.add("check-icon");
                step.appendChild(checkIcon);
              }

              rowContainer.appendChild(step);
            }
          }
        });
    });

});