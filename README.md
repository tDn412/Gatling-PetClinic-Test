# Demo Gatling - Spring PetClinic

Du an nay dung de demo kiem thu hieu nang bang Gatling Java API tren ung dung Spring PetClinic.

## Cau truc chinh

- `spring-petclinic/`: ung dung web duoc kiem thu, chay mac dinh tai `http://localhost:8080`.
- `src/test/java/petclinic/config/HttpConfig.java`: cau hinh HTTP chung cho Gatling.
- `src/test/java/petclinic/scenarios/PetClinicScenarios.java`: cac luong nguoi dung ao.
- `src/test/java/petclinic/simulations/`: cac mo hinh tai Basic, Spike va Stress.
- `src/test/resources/search_data.csv`: du lieu dong cho kich ban tim kiem owner.
- `target/gatling/<simulation-id>/index.html`: bao cao HTML sau moi lan chay.

## Chay ung dung PetClinic

Mo terminal tai thu muc `spring-petclinic`, sau do chay:

```powershell
.\mvnw.cmd spring-boot:run
```

Kiem tra ung dung tai:

```text
http://localhost:8080
```

## Chay Gatling

Mo terminal tai thu muc goc du an nay, dam bao PetClinic dang chay, sau do chay tung simulation:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=petclinic.simulations.BasicLoadSimulation"
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=petclinic.simulations.SpikeSimulation"
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=petclinic.simulations.StressSimulation"
```

Kiem tra nhanh truoc khi demo:

```powershell
.\mvnw.cmd gatling:test "-Dgatling.simulationClass=petclinic.simulations.SmokeSimulation"
```

## Cac kich ban nguoi dung

- `Read - View Vets`: vao trang chu va xem danh sach bac si thu y.
- `Read - Search Owner`: mo form tim kiem va tim owner bang du lieu CSV.
- `Write - Add Owner Pet Visit`: tao owner moi, lay `ownerId`, tao pet, lay `petId`, sau do tao visit.
- `Negative - Invalid Owner Form`: gui form owner sai du lieu de kiem tra validation.

Ty le luu luong trong `randomSwitch` hien tai:

- 50% xem danh sach vets.
- 25% tim kiem owner.
- 20% tao owner/pet/visit.
- 5% submit form loi.

## Mo hinh tai

- `BasicLoadSimulation`: warm-up bang 100 virtual users trong 30 giay, sau do 100 users/s trong 60 giay.
- `SpikeSimulation`: dua 300 virtual users vao cung luc de kiem tra soc tai.
- `StressSimulation`: tang arrival rate theo bac 10, 30, 50, 70, 90 users/s.
- `SmokeSimulation`: chay 10 virtual users de xac minh nhanh script va correlation.

Luu y: cac simulation dang dung open workload model. `users/s` la toc do user moi vao he thong, khong phai so nguoi dung dong thoi.

Neu muon tai ca CSS/JS/images nhu trinh duyet, co the them `inferHtmlResources()` vao `HttpConfig`. Khi chay localhost voi tai cao, nen giam users/s hoac tang tai nguyen may sinh tai de tranh loi can cong ket noi cuc bo.

## Doc bao cao

Sau khi chay xong, mo file:

```text
target/gatling/<ten-simulation-va-timestamp>/index.html
```

Can tap trung vao cac chi so:

- `OK/KO` va `% KO`.
- `95th pct`, `99th pct`, `Max`.
- `Cnt/s`.
- Bang `Errors` neu simulation fail.
- Group metrics cho tung luong nghiep vu.

## Gioi han demo

- Server va Gatling co the dang chay cung may, nen ket qua bi anh huong boi CPU/RAM cuc bo.
- Moi truong localhost lam latency thap hon moi truong that.
- Neu PetClinic dung H2/in-memory, ket qua khong phan anh day du database production.
- Chua thu thap rieng CPU, RAM, GC, Tomcat threads va DB connections; cac thong so nay nen duoc them neu muon phan tich bottleneck sau hon.
