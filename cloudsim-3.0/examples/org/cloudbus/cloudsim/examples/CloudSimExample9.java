package org.cloudbus.cloudsim.examples;

import java.util.*;
import org.cloudbus.cloudsim.*;
import org.cloudbus.cloudsim.core.CloudSim;
import org.cloudbus.cloudsim.provisioners.*;

public class CloudSimExample9 {

    private static List<Cloudlet> cloudletList;
    private static List<Vm> vmlist;

    public static void main(String[] args) {

        Log.printLine("Starting CloudSimExample9...");

        try {
            int num_user = 1;
            Calendar calendar = Calendar.getInstance();
            CloudSim.init(num_user, calendar, false);

            Datacenter dc0 = createDatacenter("Datacenter_0");
            Datacenter dc1 = createDatacenter("Datacenter_1");
            Datacenter dc2 = createDatacenter("Datacenter_2");

            DatacenterBroker broker = createBroker();
            int brokerId = broker.getId();

            // ================= VM =================
            vmlist = new ArrayList<>();

            Vm vm0 = new Vm(0, brokerId, 1000, 1, 512, 1000, 10000, "Xen",
                    new CloudletSchedulerTimeShared());

            Vm vm1 = new Vm(1, brokerId, 1000, 1, 512, 1000, 10000, "Xen",
                    new CloudletSchedulerTimeShared());

            vmlist.add(vm0);
            vmlist.add(vm1);
            broker.submitVmList(vmlist);

            // ================= CLOUDLETS =================
            cloudletList = new ArrayList<>();

            for (int i = 0; i < 5; i++) {
                Cloudlet cl = new Cloudlet(i, 400000, 1, 300, 300,
                        new UtilizationModelFull(),
                        new UtilizationModelFull(),
                        new UtilizationModelFull());
                cl.setUserId(brokerId);
                cloudletList.add(cl);
            }

            // ================= MENU =================
            Scanner sc = new Scanner(System.in);

            System.out.println("\nChoose Scenario:");
            System.out.println("1. Manual Mapping");
            System.out.println("2. FCFS");
            System.out.println("3. Round Robin");

            int choice = sc.nextInt();

            switch (choice) {

                case 1:
                    // Manual Mapping
                    cloudletList.get(3).setVmId(0);
                    cloudletList.get(4).setVmId(0);

                    cloudletList.get(1).setVmId(1);
                    cloudletList.get(2).setVmId(1);
                    break;

                case 2:
                    // FCFS
                    int vmIndex = 0;
                    for (Cloudlet cl : cloudletList) {
                        cl.setVmId(vmIndex % 2);
                        vmIndex++;
                    }
                    break;

                case 3:
                    // Round Robin
                    int i = 0;
                    for (Cloudlet cl : cloudletList) {
                        cl.setVmId(i % 2);
                        i++;
                    }
                    break;

                default:
                    System.out.println("Invalid choice");
                    return;
            }

            broker.submitCloudletList(cloudletList);

            // ================= RUN =================
            CloudSim.startSimulation();
            CloudSim.stopSimulation();

            List<Cloudlet> result = broker.getCloudletReceivedList();
            printCloudletList(result);

            Log.printLine("CloudSimExample9 finished!");

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // ================= DATACENTER =================
    private static Datacenter createDatacenter(String name) {

        List<Host> hostList = new ArrayList<>();

        for (int i = 0; i < 3; i++) {

            List<Pe> peList = new ArrayList<>();
            peList.add(new Pe(0, new PeProvisionerSimple(1000)));

            hostList.add(new Host(
                    i,
                    new RamProvisionerSimple(2048),
                    new BwProvisionerSimple(10000),
                    1000000,
                    peList,
                    new VmSchedulerTimeShared(peList)
            ));
        }

        DatacenterCharacteristics characteristics =
                new DatacenterCharacteristics(
                        "x86", "Linux", "Xen",
                        hostList, 10.0, 3.0,
                        0.05, 0.001, 0.0);

        Datacenter datacenter = null;

        try {
            datacenter = new Datacenter(name, characteristics,
                    new VmAllocationPolicySimple(hostList),
                    new LinkedList<Storage>(), 0);
        } catch (Exception e) {
            e.printStackTrace();
        }

        return datacenter;
    }

    // ================= BROKER =================
    private static DatacenterBroker createBroker() {
        try {
            return new DatacenterBroker("Broker");
        } catch (Exception e) {
            return null;
        }
    }

    // ================= OUTPUT =================
    private static void printCloudletList(List<Cloudlet> list) {

        String indent = "    ";
        Log.printLine("\n========== OUTPUT ==========");

        for (Cloudlet cl : list) {
            Log.printLine(indent +
                    "Cloudlet " + cl.getCloudletId() +
                    " | VM " + cl.getVmId() +
                    " | Status " + cl.getCloudletStatus());
        }
    }
}